// 음식 목록을 불러와 표시하고 필요한 상세·등록 화면을 연결합니다.
import axios from 'axios'
import { useEffect, useState } from 'react'
import { searchFoodsWithFavorites, setFoodFavorite } from '../../api/memberFoodApi.js'

export function FavoriteButton({ memberId, food, refresh }) {
    // 저장 요청 진행 상태입니다.
    const [saving, setSaving] = useState(false)
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')
    const favorite = Boolean(food.is_favorite)

    async function toggle() {
        if (saving) return
        setSaving(true)
        setError('')
        try {
            await setFoodFavorite(memberId, food.food_id, !favorite)
            refresh()
        } catch {
            setError('즐겨찾기를 변경하지 못했습니다. 다시 조회해 주세요.')
        } finally {
            setSaving(false)
        }
    }

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <>
            <button className="food-favorite" type="button" aria-pressed={favorite} disabled={saving}
                title={favorite ? "즐겨찾기 해제" : "즐겨찾기 등록"} aria-label={food.food_name + (favorite ? ' 즐겨찾기 해제' : ' 즐겨찾기 등록')}
                onClick={toggle}>{favorite ? '★' : '☆'}</button>
            {error && <span className="food-favorite-error" role="alert">{error}</span>}
        </>
    )
}

// 음식 등의 목록에 공통으로 사용할 검색·정렬·페이징 상태와 조회 결과를 관리합니다.
export function CatalogSearch({ ownerId, endpoint, searchLabel, children, loadPage, afterSearchForm }) {
    // 화면에서 입력하는 검색·정렬·페이지 조건입니다.
    const [filters, setFilters] = useState(() => ({ member_id: String(ownerId), keyword: '', sort: 'asc', size: '10' }))
    // 서버에 전달할 확정된 조회 조건입니다.
    const [query, setQuery] = useState(() => ({...filters, page: 0, ...(loadPage ? {favoritesOnly: false} : {})}))
    // 현재 조회 조건에 대한 조회 결과를 저장합니다.
    const [result, setResult] = useState(null)
    // 즐겨찾기 목록만 보여 줄지 결정합니다.
    const [favoritesOnly, setFavoritesOnly] = useState(false)

    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        if (!query) return
        // 화면 이동이나 조건 변경 시 이전 요청을 취소하기 위해 사용합니다.
        const request = new AbortController()

        const fetchPage = loadPage ? loadPage(query, request.signal)
            : axios.get(endpoint, { params: query, withCredentials: true, signal: request.signal }).then(({ data }) => data)
        fetchPage
            .then((data) => {
                if (!request.signal.aborted && data.number > 0 && data.number >= data.totalPages) {
                    setQuery({ ...query, page: Math.max(0, data.totalPages - 1) })
                    return
                }
                if (!request.signal.aborted) setResult({ query, data })
            })
            .catch((error) => {
                if (!request.signal.aborted) {
                    const status = error.response?.status
                    const message = status === 404 ? '회원을 찾을 수 없습니다.' : '검색 결과를 불러오지 못했습니다.'
                    setResult({ query, message })
                }
            })

        return () => request.abort()
    }, [endpoint, loadPage, query])

    function changeFilter(event) {
        const { name, value } = event.target
        setFilters((previous) => ({ ...previous, [name]: value }))
        setQuery(null)
        setResult(null)
    }

    function search(event) {
        event.preventDefault()
        setQuery({ ...filters, keyword: filters.keyword.trim(), page: 0, ...(loadPage ? { favoritesOnly } : {}) })
    }

    function reset() {
        const next = { member_id: filters.member_id, keyword: '', sort: 'asc', size: '10' }
        setFilters(next)
        setFavoritesOnly(false)
        setQuery({ ...next, page: 0, ...(loadPage ? {favoritesOnly: false} : {}) })
        setResult(null)
    }

    function movePage(page) {
        setQuery({ ...query, page })
    }

    const current = result?.query === query ? result : null
    const data = current?.data

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <>
            <form className={loadPage ? "food-search-form" : undefined} onSubmit={search}>
                
                <label>{searchLabel}
                    <input name="keyword" type="search" value={filters.keyword} onChange={changeFilter} />
                </label>
                <label>이름 정렬
                    <select name="sort" value={filters.sort} onChange={changeFilter}>
                        <option value="asc">오름차순</option>
                        <option value="desc">내림차순</option>
                    </select>
                </label>
                <label>페이지당 항목 수
                    <select name="size" value={filters.size} onChange={changeFilter}>
                        <option value="10">10개</option>
                        <option value="20">20개</option>
                        <option value="50">50개</option>
                    </select>
                </label>
                <button type="submit" disabled={Boolean(query && !current)}>조회</button>{' '}
                <button type="button" onClick={reset}>초기화</button>
                {loadPage && <div className="food-switch" role="group" aria-label="음식 목록 범위">
                    {[false, true].map((only) => (
                        <button key={String(only)} type="button" aria-pressed={favoritesOnly === only} onClick={() => {
                            setFavoritesOnly(only)
                            if (query) setQuery({ ...query, favoritesOnly: only, page: 0 })
                        }}>{only ? '즐겨찾기만 보기' : '전체 보기'}</button>
                    ))}
                </div>}
            </form>
            {afterSearchForm?.(query?.member_id ?? filters.member_id)}
            {!query && <p>검색 조건을 입력해 조회하세요.</p>}
            {query && !current && <p role="status">검색 중입니다.</p>}
            {current?.message && <p role="alert">{current.message}</p>}
            {data && (
                <>
                    <p role="status">검색 결과 {data.totalElements}개</p>
                    {data.content.length === 0 ? <p>검색 조건에 맞는 결과가 없습니다.</p> : children(data.content, query.member_id,
                        () => setQuery((active) => active === query ? { ...active } : active))}
                    {data.totalPages > 0 && (
                        <nav className={loadPage ? "food-pagination" : undefined} aria-label="검색 결과 페이지">
                            <button type="button" disabled={data.number === 0} onClick={() => movePage(data.number - 1)}>이전</button>
                            {' '}{data.number + 1} / {data.totalPages}{' '}
                            <button type="button" disabled={data.number + 1 >= data.totalPages}
                                onClick={() => movePage(data.number + 1)}>다음</button>
                        </nav>
                    )}
                </>
            )}
        </>
    )
}

export function FoodCard({ food, savedFood, memberId, refresh, detailHref }) {
    const entry = savedFood ?? food
    const nutrition = [['탄수화물', food?.carbohydrate_g], ['단백질', food?.protein_g], ['지방', food?.fat_g]]

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <article className="food-card food-card--catalog">
            <div className="food-card__heading">
                <h2>{entry.food_name}</h2>
                <FavoriteButton memberId={memberId} food={entry} refresh={refresh} />
            </div>
            <p className="food-card__serving">
                {food?.food_category ?? '분류 없음'}
                {food?.serving_size_g != null && ' · 기준량 ' + food.serving_size_g + ' g'}
            </p>
            <p className="food-card__calories">
                {food?.calories_kcal == null ? '—' : food.calories_kcal} <span>kcal</span>
            </p>
            <dl className="food-card__macros" aria-label="주요 영양정보">
                {nutrition.map(([name, amount]) => (
                    <div key={name}><dt>{name}</dt><dd>{amount == null ? '—' : amount + ' g'}</dd></div>
                ))}
            </dl>
            {savedFood && (
                <p className="food-card__serving">
                    별칭 {savedFood.nickname ?? '—'} · 기본 섭취량 {savedFood.default_serving_g == null ? '—' : savedFood.default_serving_g + ' g'}
                </p>
            )}
            <div className="food-card__links">
                {food && <a href={'/?page=foods&food_id=' + food.food_id}>영양정보 자세히 보기</a>}
                {detailHref && <a href={detailHref}>개인 음식 상세</a>}
            </div>
        </article>
    )
}

function FoodList({ownerId}) {
    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>음식 찾기</h1>
            <p>음식명으로 검색하고 영양정보를 확인해 보세요.</p>
            <CatalogSearch ownerId={ownerId} endpoint="/api/foods/search" searchLabel="음식명 검색" loadPage={searchFoodsWithFavorites}
                afterSearchForm={(memberId) => (
                    <p>
                        <a href={`/?page=foods&mode=create&member_id=${encodeURIComponent(memberId)}`}>새 음식 등록</a>
                        {' | '}
                        <a href={`/?page=foods&section=member_foods&member_id=${encodeURIComponent(memberId)}`}>내 음식 관리</a>
                    </p>
                )}>
              {(foods, memberId, refresh) => (
                <div className="food-card-grid">
                    {foods.map((food) => (
                        <FoodCard key={food.food_id} food={food} memberId={memberId} refresh={refresh} />
                    ))}
                </div>
              )}
            </CatalogSearch>
        </section>
    )
}

export default FoodList
