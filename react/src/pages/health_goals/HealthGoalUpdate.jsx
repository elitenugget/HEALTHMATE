// 건강 목표 기존 기록을 불러온 뒤 수정한 입력값을 저장합니다.
import axios from 'axios'
import {useEffect, useState} from 'react'

const emptyForm = {
    member_id: '',
    goal_type: 'WEIGHT',
    target_value: '',
    target_unit: '',
    start_value: '',
    start_date: '',
    end_date: '',
    goal_status: 'ACTIVE',
}

function HealthGoalUpdate({goalId}) {
    // 폼 입력값입니다. 각 입력창은 이 상태를 사용합니다.
    const [form, setForm] = useState(emptyForm)
    // 데이터 조회 중인지 나타냅니다.
    const [loading, setLoading] = useState(true)
    // 저장 요청 중에는 중복 제출을 막는 상태입니다.
    const [submitting, setSubmitting] = useState(false)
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
                const healthGoal = response.data
                setForm({
                    member_id: healthGoal.member_id ?? '',
                    goal_type: healthGoal.goal_type ?? 'WEIGHT',
                    target_value: healthGoal.target_value ?? '',
                    target_unit: healthGoal.target_unit ?? '',
                    start_value: healthGoal.start_value ?? '',
                    start_date: healthGoal.start_date ?? '',
                    end_date: healthGoal.end_date ?? '',
                    goal_status: healthGoal.goal_status ?? 'ACTIVE',
                })
            } catch {
                setError('건강 목표 정보를 불러오지 못했습니다.')
            } finally {
                setLoading(false)
            }
        }

        fetchHealthGoal()
    }, [goalId])

    // 입력창의 name과 value를 사용해 해당 폼 상태만 갱신합니다.
    const handleChange = (event) => {
        const {name, value} = event.target
        setForm((currentForm) => ({
            ...currentForm,
            [name]: value,
            ...(name === 'goal_type' ? {target_unit: {WEIGHT: 'kg', CALORIE: 'kcal', PROTEIN: 'g', EXERCISE: 'min'}[value]} : {}),
        }))
    }

    // 폼의 기본 제출 동작을 처리하고 입력값을 API 요청 형식으로 전달합니다.
    const handleSubmit = async (event) => {
        event.preventDefault()
        if (submitting) return
        setSubmitting(true)
        setError('')

        // 서버 DTO가 받는 snake_case 키에 맞춰 전송할 값을 구성합니다.
        const requestData = {
            ...form,
            member_id: Number(form.member_id),
            target_value: Number(form.target_value),
            start_value: form.start_value === '' ? null : Number(form.start_value),
            end_date: form.end_date || null,
        }

        try {
            await axios.put(`/api/health-goals/${goalId}`, requestData, {
                withCredentials: true,
            })
            window.location.href = `/?page=health_goals&goal_id=${goalId}` + '&notice=updated'
        } catch (exception) {
            const status = exception.response?.status
            setError(status === 400 ? '입력값을 확인해 주세요.' : status === 404 ? '대상 기록을 찾을 수 없습니다.' : status === 409 ? '중복 또는 관련 기록 때문에 처리할 수 없습니다.' : '건강 목표를 수정하지 못했습니다.')
            setSubmitting(false)
        }
    }

    if (loading) {
        return <p>건강 목표 정보를 불러오는 중입니다.</p>
    }

    if (!form.member_id) return <p role="alert">{error || '수정할 기록이 없습니다.'}</p>

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>건강 목표 수정</h1>
            {error && <p role="alert">{error}</p>}
            <p>필수 입력 항목은 *로 표시됩니다.</p>
            <form onSubmit={handleSubmit}>
                <label>
                    목표 유형
                    <select name="goal_type" value={form.goal_type} onChange={handleChange}>
                        <option value="WEIGHT">체중</option>
                        <option value="CALORIE">섭취 열량</option>
                        <option value="PROTEIN">단백질</option>
                        <option value="EXERCISE">운동</option>
                    </select>
                </label>
                <label>
                    목표값 *
                    <input type="number" min="0.01" step="0.01" name="target_value" value={form.target_value}
                           onChange={handleChange} required/>
                </label>
                <label>
                    목표 단위 (체중 kg, 열량 kcal, 단백질 g, 운동 min) *
                    <input name="target_unit" placeholder={({WEIGHT: "kg", CALORIE: "kcal", PROTEIN: "g", EXERCISE: "min"})[form.goal_type]} maxLength="20" value={form.target_unit} onChange={handleChange} required/>
                </label>
                <label>
                    시작값
                    <input type="number" min="0.01" step="0.01" name="start_value" value={form.start_value}
                           onChange={handleChange}/>
                </label>
                <label>
                    시작일 *
                    <input type="date" name="start_date" value={form.start_date} onChange={handleChange} required/>
                </label>
                <label>
                    종료일
                    <input type="date" name="end_date" min={form.start_date || undefined} value={form.end_date} onChange={handleChange}/>
                </label>
                <label>
                    목표 상태
                    <select name="goal_status" value={form.goal_status} onChange={handleChange}>
                        <option value="ACTIVE">진행 중</option>
                        <option value="ACHIEVED">완료</option>
                        <option value="STOPPED">중단</option>
                    </select>
                </label>
                <button type="submit" disabled={submitting || !form.member_id}>
                    {submitting ? '수정 중...' : '수정'}
                </button>
            </form>
            <a href={`/?page=health_goals&goal_id=${goalId}`}>취소 · 상세조회로</a>
        </section>
    )
}

export default HealthGoalUpdate
