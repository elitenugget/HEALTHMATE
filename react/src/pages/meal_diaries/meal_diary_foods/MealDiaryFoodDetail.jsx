// 섭취 음식 기록 한 건을 조회해 상세 정보와 관리 버튼을 표시합니다.
import axios from 'axios'
import {useEffect, useState} from 'react'

function MealDiaryFoodDetail({mealDiaryFoodId}) {
    const [mealDiaryFood, setMealDiaryFood] = useState(null)
    const [foodName, setFoodName] = useState('')
    // 데이터 조회 중인지 나타냅니다.
    const [loading, setLoading] = useState(true)
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')

    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        // API로 필요한 데이터을 조회하고 화면 상태에 반영합니다.
        const fetchMealDiaryFood = async () => {
            try {
                const response = await axios.get(`/api/meal-diary-foods/${mealDiaryFoodId}`, {
                    withCredentials: true,
                })
                setMealDiaryFood(response.data)
                try {
                    const {data: food} = await axios.get(`/api/foods/${response.data.food_id}`, {withCredentials: true})
                    setFoodName(food.food_name)
                } catch {
                    setFoodName('음식명 조회 실패')
                }
            } catch {
                setError('식단 음식 상세 정보를 불러오지 못했습니다.')
            } finally {
                setLoading(false)
            }
        }

        fetchMealDiaryFood()
    }, [mealDiaryFoodId])

    if (loading) {
        return <p>식단 음식 상세 정보를 불러오는 중입니다.</p>
    }

    if (error) {
        return <p>{error}</p>
    }

    if (!mealDiaryFood) {
        return <p>식단 음식 정보가 없습니다.</p>
    }

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>식단 음식 상세 정보</h1>
            <dl>
                <dt>음식명</dt>
                <dd>{foodName || '음식명 조회 중'}</dd>
                <dt>섭취량(g)</dt>
                <dd>{mealDiaryFood.serving_g}</dd>
                <dt>칼로리(kcal)</dt>
                <dd>{mealDiaryFood.calories_kcal}</dd>
                <dt>탄수화물(g)</dt>
                <dd>{mealDiaryFood.carbohydrate_g}</dd>
                <dt>단백질(g)</dt>
                <dd>{mealDiaryFood.protein_g}</dd>
                <dt>지방(g)</dt>
                <dd>{mealDiaryFood.fat_g}</dd>
                <dt>생성 시각</dt>
                <dd>{mealDiaryFood.created_at}</dd>
            </dl>
            <a href={`/?page=meal_diaries&section=meal_diary_foods&mode=update&meal_diary_food_id=${mealDiaryFoodId}`}>식단
                음식 수정</a>
            {' | '}
            <a href={`/?page=meal_diaries&section=meal_diary_foods&mode=delete&meal_diary_food_id=${mealDiaryFoodId}`}>식단
                음식 삭제</a>
            {' | '}
            <a href="/?page=meal_diaries&section=meal_diary_foods">식단 음식 목록으로</a>
        </section>
    )
}

export default MealDiaryFoodDetail
