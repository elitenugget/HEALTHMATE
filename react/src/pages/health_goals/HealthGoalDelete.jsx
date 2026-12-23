// 건강 목표 삭제 대상과 확인 화면을 표시하고 삭제 성공 후 연결된 화면으로 돌아갑니다.
import axios from 'axios'
import {useEffect, useState} from 'react'

function HealthGoalDelete({goalId}) {
    const [healthGoal, setHealthGoal] = useState(null)
    // 데이터 조회 중인지 나타냅니다.
    const [loading, setLoading] = useState(true)
    // 삭제 요청 중에는 중복 클릭을 막는 상태입니다.
    const [deleting, setDeleting] = useState(false)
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
                setError('삭제할 건강 목표 정보를 불러오지 못했습니다.')
            } finally {
                setLoading(false)
            }
        }

        fetchHealthGoal()
    }, [goalId])

    // 사용자의 삭제 확인을 거쳐 서버에 삭제 요청을 보냅니다.
    const handleDelete = async () => {
        if (deleting) return
        if (!window.confirm('이 건강 목표를 삭제하시겠습니까?')) {
            return
        }

        setDeleting(true)
        setError('')
        try {
            await axios.delete(`/api/health-goals/${goalId}`, {
                withCredentials: true,
            })
            window.location.href = `/?page=health_goals&member_id=${healthGoal.member_id}` + '&notice=deleted'
        } catch (exception) {
            const status = exception.response?.status
            setError(status === 400 ? '입력값을 확인해 주세요.' : status === 404 ? '대상 기록을 찾을 수 없습니다.' : status === 409 ? '중복 또는 관련 기록 때문에 처리할 수 없습니다.' : '건강 목표를 삭제하지 못했습니다.')
            setDeleting(false)
        }
    }

    if (loading) {
        return <p>삭제할 건강 목표 정보를 불러오는 중입니다.</p>
    }

    if (error && !healthGoal) {
        return <p>{error}</p>
    }

    if (!healthGoal) {
        return <p>삭제할 건강 목표 정보가 없습니다.</p>
    }

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>건강 목표 삭제</h1>
            <p>
                {({WEIGHT: "체중", CALORIE: "섭취 열량", PROTEIN: "단백질", EXERCISE: "운동"})[healthGoal.goal_type]} ( {healthGoal.target_value}{' '}
                {healthGoal.target_unit})를 삭제합니다.
            </p>
            {error && <p role="alert">{error}</p>}
            <button type="button" onClick={handleDelete} disabled={deleting}>
                {deleting ? '삭제 중...' : '삭제'}
            </button>
            {' '}
            <a href={`/?page=health_goals&goal_id=${healthGoal.goal_id}`}>취소</a>
        </section>
    )
}

export default HealthGoalDelete
