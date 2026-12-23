// 섭취 음식 목록을 불러와 표시하고 필요한 상세·등록 화면을 연결합니다.
import axios from 'axios'
import {useEffect, useState} from 'react'

function MealDiaryFoodList() {
    const [mealDiaryFoods, setMealDiaryFoods] = useState([])
    // 데이터 조회 중인지 나타냅니다.
    const [loading, setLoading] = useState(true)
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')

    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        // API로 필요한 목록을 조회하고 화면 상태에 반영합니다.
        const fetchMealDiaryFoods = async () => {
            try {
                const response = await axios.get('/api/meal-diary-foods', {
                    withCredentials: true,
                })
                setMealDiaryFoods(response.data)
            } catch {
                setError('식단 음식 목록을 불러오지 못했습니다.')
            } finally {
                setLoading(false)
            }
        }

        fetchMealDiaryFoods()
    }, [])

    if (loading) {
        return <p>식단 음식 목록을 불러오는 중입니다.</p>
    }

    if (error) {
        return <p>{error}</p>
    }

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>식단 음식 목록</h1>
            <p>
                <a href="/?page=meal_diaries">음식을 추가할 식단 선택</a>
            </p>
            {mealDiaryFoods.length === 0 ? (
                <p>등록된 식단 음식이 없습니다.</p>
            ) : (
                <table>
                    <thead>
                    <tr>
                        <th>식단 음식 번호</th>
                        <th>식단 기록 번호</th>
                        <th>음식 번호</th>
                        <th>섭취량(g)</th>
                        <th>칼로리(kcal)</th>
                        <th>탄수화물(g)</th>
                        <th>단백질(g)</th>
                        <th>지방(g)</th>
                        <th>생성 시각</th>
                    </tr>
                    </thead>
                    <tbody>
                    {mealDiaryFoods.map((mealDiaryFood) => (
                        <tr key={mealDiaryFood.meal_diary_food_id}>
                            <td>
                                <a href={`/?page=meal_diaries&section=meal_diary_foods&meal_diary_food_id=${mealDiaryFood.meal_diary_food_id}`}>
                                    {mealDiaryFood.meal_diary_food_id}
                                </a>
                            </td>
                            <td>{mealDiaryFood.meal_diary_id}</td>
                            <td>{mealDiaryFood.food_id}</td>
                            <td>{mealDiaryFood.serving_g}</td>
                            <td>{mealDiaryFood.calories_kcal}</td>
                            <td>{mealDiaryFood.carbohydrate_g}</td>
                            <td>{mealDiaryFood.protein_g}</td>
                            <td>{mealDiaryFood.fat_g}</td>
                            <td>{mealDiaryFood.created_at}</td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            )}
            <a href="/?page=meal_diaries">식단 기록 목록으로</a>
        </section>
    )
}

export default MealDiaryFoodList
