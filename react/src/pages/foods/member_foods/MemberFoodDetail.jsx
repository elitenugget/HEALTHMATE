// 내 음식 기록 한 건을 조회해 상세 정보와 관리 버튼을 표시합니다.
import axios from 'axios'
import {useEffect, useState} from 'react'

function MemberFoodDetail({memberFoodId}) {
    // 조회한 내 음식 정보를 저장합니다.
    const [memberFood, setMemberFood] = useState(null)
    const [foodName, setFoodName] = useState('')
    // 데이터 조회 중인지 나타냅니다.
    const [loading, setLoading] = useState(true)
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')

    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        // API로 필요한 데이터을 조회하고 화면 상태에 반영합니다.
        const fetchMemberFood = async () => {
            try {
                const response = await axios.get(`/api/member-foods/${memberFoodId}`, {
                    withCredentials: true,
                })
                setMemberFood(response.data)
                try {
                    const {data: food} = await axios.get(`/api/foods/${response.data.food_id}`, {withCredentials: true})
                    setFoodName(food.food_name)
                } catch {
                    setFoodName('음식명 조회 실패')
                }
            } catch {
                setError('개인 음식 상세 정보를 불러오지 못했습니다.')
            } finally {
                setLoading(false)
            }
        }

        fetchMemberFood()
    }, [memberFoodId])

    if (loading) {
        return <p>개인 음식 상세 정보를 불러오는 중입니다.</p>
    }

    if (error) {
        return <p>{error}</p>
    }

    if (!memberFood) {
        return <p>개인 음식 정보가 없습니다.</p>
    }

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>개인 음식 상세 정보</h1>
            <dl>
                <dt>음식명</dt>
                <dd>{foodName || '음식명 조회 중'}</dd>
                <dt>별칭</dt>
                <dd>{memberFood.nickname ?? '-'}</dd>
                <dt>기본 섭취량(g)</dt>
                <dd>{memberFood.default_serving_g ?? '-'}</dd>
                <dt>즐겨찾기</dt>
                <dd>{memberFood.is_favorite ? '예' : '아니오'}</dd>
                <dt>생성 시각</dt>
                <dd>{memberFood.created_at}</dd>
            </dl>
            <a href={`/?page=foods&section=member_foods&mode=update&member_food_id=${memberFood.member_food_id}`}>
                개인 음식 수정
            </a>
            {' | '}
            <a href={`/?page=foods&section=member_foods&mode=delete&member_food_id=${memberFood.member_food_id}`}>
                개인 음식 삭제
            </a>
            {' | '}
            <a href={`/?page=foods&section=member_foods&member_id=${memberFood.member_id}`}>개인 음식 목록으로</a>
        </section>
    )
}

export default MemberFoodDetail
