// 식단 기록 입력값을 받아 등록 요청을 보내고 성공 후 해당 화면으로 이동합니다.
import axios from 'axios'
import {useState} from 'react'

const initialForm = {
    member_id: '',
    meal_date: '',
    meal_type: 'BREAKFAST',
    meal_time: '',
    memo: '',
}

function MealDiaryCreate({ownerId}) {
    // 폼 입력값입니다. 각 입력창은 이 상태를 사용합니다.
    const [form, setForm] = useState(() => ({
        ...initialForm,
        member_id: String(ownerId),
        meal_date: new URLSearchParams(window.location.search).get('meal_date') || new Date().toLocaleDateString('sv-SE'),
        meal_time: (new URLSearchParams(window.location.search).get('meal_date') || new Date().toLocaleDateString('sv-SE')) + 'T' + new Date().toTimeString().slice(0, 5),
    }))
    // 저장 요청 중에는 중복 제출을 막는 상태입니다.
    const [submitting, setSubmitting] = useState(false)
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')

    // 입력창의 name과 value를 사용해 해당 폼 상태만 갱신합니다.
    const handleChange = (event) => {
        const {name, value} = event.target
        setForm((currentForm) => ({
            ...currentForm,
            [name]: value,
            ...(name === 'meal_date' && value && currentForm.meal_time
                ? {meal_time: value + currentForm.meal_time.slice(10)} : {}),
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
            member_id: Number(form.member_id),
            meal_date: form.meal_date,
            meal_type: form.meal_type,
            meal_time: form.meal_time || null,
            memo: form.memo || null,
        }

        try {
            const response = await axios.post('/api/meal-diaries', requestData, {
                withCredentials: true,
            })
            window.location.href = `/?page=meal_diaries&meal_diary_id=${response.data.meal_diary_id}` + '&notice=created'
        } catch (exception) {
            const status = exception.response?.status
            setError(status === 400 ? '입력값을 확인해 주세요.' : status === 404 ? '대상 기록을 찾을 수 없습니다.' : status === 409 ? '중복 또는 관련 기록 때문에 처리할 수 없습니다.' : '식단 기록을 등록하지 못했습니다.')
            setSubmitting(false)
        }
    }

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>식단 기록 등록</h1>
            {error && <p role="alert">{error}</p>}
            <p>필수 입력 항목은 *로 표시됩니다.</p>
            <form onSubmit={handleSubmit}>
                
                <label>
                    식사 날짜 *
                    <input type="date" name="meal_date" value={form.meal_date} onChange={handleChange} required/>
                </label>
                <label>
                    식사 구분 *
                    <select name="meal_type" value={form.meal_type} onChange={handleChange} required>
                        <option value="BREAKFAST">아침</option>
                        <option value="LUNCH">점심</option>
                        <option value="DINNER">저녁</option>
                        <option value="SNACK">간식</option>
                    </select>
                </label>
                <label>
                    식사 시각
                    <input type="datetime-local" name="meal_time" value={form.meal_time} onChange={handleChange}/>
                </label>
                <label>
                    메모
                    <textarea name="memo" maxLength="500" value={form.memo} onChange={handleChange}/>
                </label>
                <button type="submit" disabled={submitting}>
                    {submitting ? '등록 중...' : '등록'}
                </button>
            </form>
            <a href={`/?page=meal_diaries&member_id=${encodeURIComponent(form.member_id)}&meal_date=${form.meal_date}`}>취소 · 식단 기록 목록으로</a>
        </section>
    )
}

export default MealDiaryCreate
