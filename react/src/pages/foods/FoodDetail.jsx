// 음식 기록 한 건을 조회해 상세 정보와 관리 버튼을 표시합니다.
import axios from 'axios'
import {useEffect, useState} from 'react'

function FoodDetail({foodId, ownerId}) {
    // 조회한 음식 상세 정보를 저장합니다.
    const [food, setFood] = useState(null)
    // 데이터 조회 중인지 나타냅니다.
    const [loading, setLoading] = useState(true)
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')

    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        // API로 필요한 데이터을 조회하고 화면 상태에 반영합니다.
        const fetchFood = async () => {
            try {
                const response = await axios.get(`/api/foods/${foodId}`, {
                    withCredentials: true,
                })
                setFood(response.data)
            } catch {
                setError('음식 상세 정보를 불러오지 못했습니다.')
            } finally {
                setLoading(false)
            }
        }

        fetchFood()
    }, [foodId])

    if (loading) {
        return <p>음식 상세 정보를 불러오는 중입니다.</p>
    }

    if (error) {
        return <p>{error}</p>
    }

    if (!food) {
        return <p>음식 정보가 없습니다.</p>
    }

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>음식 상세 정보</h1>
            <dl>
                <dt>음식명</dt>
                <dd>{food.food_name}</dd>
                <dt>분류</dt>
                <dd>{food.food_category ?? '-'}</dd>
                <dt>기준량(g)</dt>
                <dd>{food.serving_size_g}</dd>
                <dt>열량(kcal)</dt>
                <dd>{food.calories_kcal}</dd>
                <dt>탄수화물(g)</dt>
                <dd>{food.carbohydrate_g}</dd>
                <dt>단백질(g)</dt>
                <dd>{food.protein_g}</dd>
                <dt>지방(g)</dt>
                <dd>{food.fat_g}</dd>
                <dt>당류(g)</dt>
                <dd>{food.sugar_g ?? '-'}</dd>
                <dt>나트륨(mg)</dt>
                <dd>{food.sodium_mg ?? '-'}</dd>
                <dt>공개 여부</dt>
                <dd>{food.is_public ? '공개' : '비공개'}</dd>
                <dt>생성 시각</dt>
                <dd>{food.created_at}</dd>
                <dt>수정 시각</dt>
                <dd>{food.updated_at}</dd>
            </dl>
            {food.created_by_member_id === ownerId && <a href={`/?page=foods&mode=update&food_id=${food.food_id}`}>음식 수정</a>}
            {food.created_by_member_id === ownerId && ' | '}
            {food.created_by_member_id === ownerId && <a href={`/?page=foods&mode=delete&food_id=${food.food_id}`}>음식 삭제</a>}
            {food.created_by_member_id === ownerId && ' | '}
            <a href="/?page=foods">목록으로</a>
        </section>
    )
}

export default FoodDetail
