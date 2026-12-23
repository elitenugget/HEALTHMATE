// 식단 기록 기존 기록을 불러온 뒤 수정한 입력값을 저장합니다.
import axios from 'axios'
import {useEffect, useState} from 'react'

function MealDiaryUpdate({mealDiaryId}) {
    // 폼 입력값입니다. 각 입력창은 이 상태를 사용합니다.
    const [form, setForm] = useState(null)
    // 데이터 조회 중인지 나타냅니다.
    const [loading, setLoading] = useState(true)
    // 저장 요청 중에는 중복 제출을 막는 상태입니다.
    const [submitting, setSubmitting] = useState(false)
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
                const mealDiary = response.data
                setForm({
                    member_id: mealDiary.member_id ?? '',
                    meal_date: mealDiary.meal_date ?? '',
                    meal_type: mealDiary.meal_type ?? 'BREAKFAST',
                    meal_time: mealDiary.meal_time?.slice(0, 16) ?? '',
                    memo: mealDiary.memo ?? '',
                })
            } catch {
                setError('수정할 식단 기록을 불러오지 못했습니다.')
            } finally {
                setLoading(false)
            }
        }

        fetchMealDiary()
    }, [mealDiaryId])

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
            await axios.put(`/api/meal-diaries/${mealDiaryId}`, requestData, {
                withCredentials: true,
            })
            window.location.href = `/?page=meal_diaries&meal_diary_id=${mealDiaryId}` + '&notice=updated'
        } catch (exception) {
            const status = exception.response?.status
            setError(status === 400 ? '입력값을 확인해 주세요.' : status === 404 ? '대상 기록을 찾을 수 없습니다.' : status === 409 ? '중복 또는 관련 기록 때문에 처리할 수 없습니다.' : '식단 기록을 수정하지 못했습니다.')
            setSubmitting(false)
        }
    }

    if (loading) {
        return <p>수정할 식단 기록을 불러오는 중입니다.</p>
    }

    if (error && !form) {
        return <p>{error}</p>
    }

    if (!form) {
        return <p>수정할 식단 기록이 없습니다.</p>
    }

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>식단 기록 수정</h1>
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
                    {submitting ? '수정 중...' : '수정'}
                </button>
            </form>
            <a href={`/?page=meal_diaries&meal_diary_id=${mealDiaryId}`}>취소 · 상세로</a>
            {' | '}
            <a href={`/?page=meal_diaries&member_id=${form.member_id}&meal_date=${form.meal_date}`}>식단 기록 목록으로</a>
        </section>
    )
}

export default MealDiaryUpdate
