// 내 음식 목록을 불러와 표시하고 필요한 상세·등록 화면을 연결합니다.
import { useEffect, useState } from 'react'
import { searchMemberFoods } from '../../../api/memberFoodApi.js'
import { FoodCard } from '../FoodList.jsx'

const initialFilters = { member_id: '', keyword: '', sort: 'asc', size: '10', favoritesOnly: false }

function MemberFoodList({ownerId}) {
    // 화면에서 입력하는 검색·정렬·페이지 조건입니다.
    const [filters, setFilters] = useState(() => ({...initialFilters, member_id: String(ownerId)}))
    // 서버에 전달할 확정된 조회 조건입니다.
    const [query, setQuery] = useState(() => /^[1-9][0-9]*$/.test(filters.member_id) ? {...filters, page: 0} : null)
    // 현재 조회 조건에 대한 조회 결과를 저장합니다.
    const [result, setResult] = useState(null)

    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        if (!query) return
        // 화면 이동이나 조건 변경 시 이전 요청을 취소하기 위해 사용합니다.
        const request = new AbortController()
        searchMemberFoods(query, request.signal)
            .then((data) => {
                if (!request.signal.aborted && data.number > 0 && data.number >= data.totalPages) {
                    setQuery({ ...query, page: Math.max(0, data.totalPages - 1) })
                    return
                }
                if (!request.signal.aborted) setResult({ query, data })
            })
            .catch((error) => {
                if (!request.signal.aborted) {
                    const message = error.response?.status === 404
                        ? '회원을 찾을 수 없습니다.'
                        : '개인 음식 목록을 불러오지 못했습니다.'
                    setResult({ query, message })
                }
            })
        return () => request.abort()
    }, [query])

    function changeFilter(event) {
        const { name, value } = event.currentTarget
        const next = { ...filters, [name]: name === 'favoritesOnly' ? value === 'true' : value }
        setFilters(next)
        setResult(null)
        setQuery(name !== 'keyword' && query && /^[1-9][0-9]*$/.test(next.member_id)
            ? { ...next, keyword: next.keyword.trim(), page: 0 } : null)
    }

    // 폼 제출 시 입력값을 정리하여 API 요청을 보냅니다.
    function submit(event) {
        event.preventDefault()
        setQuery({ ...filters, keyword: filters.keyword.trim(), page: 0 })
    }

    function reset() {
        const next = { ...initialFilters, member_id: filters.member_id }
        setFilters(next)
        setQuery(/^[1-9][0-9]*$/.test(next.member_id) ? { ...next, page: 0 } : null)
        setResult(null)
    }

    function move(page) {
        setQuery({ ...query, page })
    }

    const current = result?.query === query ? result : null
    const data = current?.data

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>내 음식 관리</h1>
            <p><a href={`/?page=foods&section=member_foods&mode=create&member_id=${encodeURIComponent(filters.member_id)}`}>개인 음식 등록</a></p>
            <form className="food-search-form" onSubmit={submit}>
                
                <label>음식명 또는 별칭 검색
                    <input type="search" name="keyword" value={filters.keyword} onChange={changeFilter} />
                </label>
                <label>음식명 정렬
                    <select name="sort" value={filters.sort} onChange={changeFilter}>
                        <option value="asc">오름차순</option>
                        <option value="desc">내림차순</option>
                    </select>
                </label>
                <div className="food-switch" role="group" aria-label="음식 목록 범위">
                    {[false, true].map((only) => (
                        <button key={String(only)} type="button" name="favoritesOnly" value={String(only)}
                            aria-pressed={filters.favoritesOnly === only} onClick={changeFilter}>
                            {only ? '즐겨찾기만 보기' : '전체 보기'}
                        </button>
                    ))}
                </div>
                <label>페이지당 항목 수
                    <select name="size" value={filters.size} onChange={changeFilter}>
                        <option value="10">10개</option>
                        <option value="20">20개</option>
                        <option value="50">50개</option>
                    </select>
                </label>
                <div><button type="submit" disabled={Boolean(query && !current)}>검색</button>{' '}<button type="button" onClick={reset}>초기화</button></div>
            </form>
            {!query && <p>검색 조건을 입력해 주세요.</p>}
            {query && !current && <p role="status">검색 중입니다.</p>}
            {current?.message && <p role="alert">{current.message}</p>}
            {data && (
                <>
                    <p role="status">검색 결과 {data.totalElements}개</p>
                    {data.content.length === 0 ? <p>검색 조건에 맞는 음식이 없습니다.</p> : (
                        <div className="food-card-grid">
                            {data.content.map((entry) => (
                                <FoodCard key={entry.member_food_id} food={entry.food} savedFood={entry}
                                    memberId={query.member_id}
                                    refresh={() => setQuery((active) => active === query ? { ...active } : active)}
                                    detailHref={'/?page=foods&section=member_foods&member_food_id=' + entry.member_food_id} />
                            ))}
                        </div>
                    )}
                    {data.totalPages > 0 && (
                        <nav className="food-pagination" aria-label="개인 음식 결과 페이지">
                            <button type="button" disabled={data.number === 0} onClick={() => move(data.number - 1)}>이전</button>
                            {' '}<label>페이지 번호
                                <select value={data.number} onChange={(event) => move(Number(event.target.value))}>
                                    {Array.from({ length: data.totalPages }, (_, index) => (
                                        <option value={index} key={index}>{index + 1} / {data.totalPages}</option>
                                    ))}
                                </select>
                            </label>
                            <button type="button" disabled={data.number + 1 >= data.totalPages} onClick={() => move(data.number + 1)}>다음</button>
                        </nav>
                    )}
                </>
            )}
            <p><a href="/?page=foods">음식 목록으로</a></p>
        </section>
    )
}

export default MemberFoodList
