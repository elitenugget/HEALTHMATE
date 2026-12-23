// 식단 기록 기록 한 건을 조회해 상세 정보와 관리 버튼을 표시합니다.
import axios from 'axios'
import {useEffect, useState} from 'react'

import {getFoodsByDiary} from '../../api/mealDiaryFoodApi.js'

function MealDiaryDetail({mealDiaryId}) {
    // 조회한 음식 목록을 저장합니다.
    const [foods, setFoods] = useState([])
    const [foodError, setFoodError] = useState('')
    // 조회한 식단 기록을 저장합니다.
    const [mealDiary, setMealDiary] = useState(null)
    // 데이터 조회 중인지 나타냅니다.
    const [loading, setLoading] = useState(true)
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')

    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        // API로 필요한 데이터을 조회하고 화면 상태에 반영합니다.
        const fetchMealDiary = async () => {
            try {
                const response = await axios.get(`/api/meal-diaries/${mealDiaryId}`, {
                    withCredentials: true,
                })
                setMealDiary(response.data)
            } catch {
                setError('식단 기록 상세 정보를 불러오지 못했습니다.')
            } finally {
                setLoading(false)
            }
        }

        fetchMealDiary()
    }, [mealDiaryId])

    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        if (!mealDiary) return
        // 화면 이동이나 조건 변경 시 이전 요청을 취소하기 위해 사용합니다.
        const request = new AbortController()
        getFoodsByDiary(mealDiary.meal_diary_id, mealDiary.member_id, request.signal)
            .then(async ({data}) => {
                const entries = await Promise.all(data.map(async (entry) => {
                    try {
                        const {data: food} = await axios.get('/api/foods/' + entry.food_id, {
                            withCredentials: true, signal: request.signal,
                        })
                        return {...entry, name: food.food_name}
                    } catch {
                        return {...entry, name: '음식명 확인 불가'}
                    }
                }))
                if (!request.signal.aborted) setFoods(entries)
            })
            .catch(() => {
                if (!request.signal.aborted) setFoodError('섭취 음식을 불러오지 못했습니다.')
            })
        return () => request.abort()
    }, [mealDiary])

    if (loading) {
        return <p>식단 기록 상세 정보를 불러오는 중입니다.</p>
    }

    if (error) {
        return <p>{error}</p>
    }

    if (!mealDiary) {
        return <p>식단 기록 정보가 없습니다.</p>
    }

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>식단 기록 상세 정보</h1>
            <dl>
                <dt>식사 날짜</dt>
                <dd>{mealDiary.meal_date}</dd>
                <dt>식사 구분</dt>
                <dd>{({BREAKFAST: "아침", LUNCH: "점심", DINNER: "저녁", SNACK: "간식"})[mealDiary.meal_type] ?? mealDiary.meal_type}</dd>
                <dt>식사 시각</dt>
                <dd>{mealDiary.meal_time?.slice(11, 16) ?? '-'}</dd>
                <dt>메모</dt>
                <dd>{mealDiary.memo ?? '-'}</dd>
                <dt>생성 시각</dt>
                <dd>{mealDiary.created_at}</dd>
                <dt>수정 시각</dt>
                <dd>{mealDiary.updated_at}</dd>
            </dl>
            <h2>섭취 음식</h2>
            <p><a href={'/?page=meal_diaries&section=meal_diary_foods&mode=create&meal_diary_id=' + mealDiary.meal_diary_id}>+ 음식 추가</a></p>
            {foodError && <p role="alert">{foodError}</p>}
            <ul>
                {foods.map((food) => (
                    <li key={food.meal_diary_food_id}>
                        {food.name} · {food.serving_g} g{' '}
                        <a href={'/?page=meal_diaries&section=meal_diary_foods&mode=update&meal_diary_food_id=' + food.meal_diary_food_id}>수정</a>{' '}
                        <a href={'/?page=meal_diaries&section=meal_diary_foods&mode=delete&meal_diary_food_id=' + food.meal_diary_food_id}>삭제</a>
                    </li>
                ))}
            </ul>
            <a href={`/?page=meal_diaries&mode=update&meal_diary_id=${mealDiary.meal_diary_id}`}>
                식단 기록 수정
            </a>
            {' | '}
            <a href={`/?page=meal_diaries&mode=delete&meal_diary_id=${mealDiary.meal_diary_id}`}>
                식단 기록 삭제
            </a>
            {' | '}
            <a href={`/?page=meal_diaries&member_id=${mealDiary.member_id}&meal_date=${mealDiary.meal_date}`}>식단 기록 목록으로</a>
        </section>
    )
}

export default MealDiaryDetail
