// 건강 목표 기록 한 건을 조회해 상세 정보와 관리 버튼을 표시합니다.
import axios from 'axios'
import {useEffect, useState} from 'react'

const goalTypes = { WEIGHT: '체중', CALORIE: '섭취 열량', PROTEIN: '단백질', EXERCISE: '운동' }
const goalStatuses = { ACTIVE: '진행 중', ACHIEVED: '완료', STOPPED: '중단' }

function HealthGoalDetail({goalId}) {
    const [healthGoal, setHealthGoal] = useState(null)
    // 데이터 조회 중인지 나타냅니다.
    const [loading, setLoading] = useState(true)
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')

    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        // API로 필요한 데이터을 조회하고 화면 상태에 반영합니다.
        const fetchHealthGoal = async () => {
            try {
                const response = await axios.get(`/api/health-goals/${goalId}`, {
                    withCredentials: true,
                })
                setHealthGoal(response.data)
            } catch {
                setError('건강 목표 상세 정보를 불러오지 못했습니다.')
            } finally {
                setLoading(false)
            }
        }

        fetchHealthGoal()
    }, [goalId])

    if (loading) {
        return <p>건강 목표 상세 정보를 불러오는 중입니다.</p>
    }

    if (error) {
        return <p>{error}</p>
    }

    if (!healthGoal) {
        return <p>건강 목표 정보가 없습니다.</p>
    }

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>건강 목표 상세 정보</h1>
            <dl>
                <dt>목표 유형</dt>
                <dd>{goalTypes[healthGoal.goal_type] ?? '알 수 없음'}</dd>
                <dt>목표값</dt>
                <dd>{healthGoal.target_value}</dd>
                <dt>목표 단위</dt>
                <dd>{healthGoal.target_unit}</dd>
                <dt>시작값</dt>
                <dd>{healthGoal.start_value ?? '-'}</dd>
                <dt>시작일</dt>
                <dd>{healthGoal.start_date}</dd>
                <dt>종료일</dt>
                <dd>{healthGoal.end_date ?? '-'}</dd>
                <dt>상태</dt>
                <dd>{goalStatuses[healthGoal.goal_status] ?? '알 수 없음'}</dd>
                <dt>생성 시각</dt>
                <dd>{healthGoal.created_at?.slice(0, 16).replace('T', ' ') ?? '-'}</dd>
                <dt>수정 시각</dt>
                <dd>{healthGoal.updated_at?.slice(0, 16).replace('T', ' ') ?? '-'}</dd>
            </dl>
            <a href={`/?page=health_goals&mode=update&goal_id=${healthGoal.goal_id}`}>
                건강 목표 수정
            </a>
            {' | '}
            <a href={`/?page=health_goals&mode=delete&goal_id=${healthGoal.goal_id}`}>
                건강 목표 삭제
            </a>
            {' | '}
            <a href={`/?page=health_goals&member_id=${healthGoal.member_id}`}>목록으로</a>
        </section>
    )
}

export default HealthGoalDetail
