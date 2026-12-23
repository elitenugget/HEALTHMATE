// 운동 기록 기존 기록을 불러온 뒤 수정한 입력값을 저장합니다.
import axios from 'axios'
import { useEffect, useState } from 'react'

function ExerciseDiaryUpdate({ exerciseDiaryId }) {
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
    const fetchExerciseDiary = async () => {
      try {
        const response = await axios.get(
          `/api/exercise-diaries/${exerciseDiaryId}`,
          { withCredentials: true },
        )
        setForm({
          member_id: response.data.member_id ?? '',
          exercise_id: response.data.exercise_id ?? '',
          exercise_date: response.data.exercise_date ?? '',
          start_time: response.data.start_time?.slice(0, 16) ?? '',
          duration_min: response.data.duration_min ?? '',
          burned_calories_kcal: response.data.burned_calories_kcal ?? '',
          intensity: response.data.intensity ?? '',
          memo: response.data.memo ?? '',
        })
      } catch (requestError) {
        if (requestError.response?.status === 404) {
          setError('해당 운동 기록을 찾을 수 없습니다.')
        } else {
          setError('운동 기록 정보를 불러오지 못했습니다.')
        }
      } finally {
        setLoading(false)
      }
    }

    fetchExerciseDiary()
  }, [exerciseDiaryId])

  // 입력창의 name과 value를 사용해 해당 폼 상태만 갱신합니다.
  const handleChange = (event) => {
    const { name, value } = event.target
    setForm((previousForm) => ({ ...previousForm, [name]: value }))
  }

  // 폼의 기본 제출 동작을 처리하고 입력값을 API 요청 형식으로 전달합니다.
  const handleSubmit = async (event) => {
    event.preventDefault()
    setSubmitting(true)
    setError('')

    // 서버 DTO가 받는 snake_case 키에 맞춰 전송할 값을 구성합니다.
    const requestBody = {
      ...form,
      member_id: Number(form.member_id),
      exercise_id: Number(form.exercise_id),
      duration_min: Number(form.duration_min),
      start_time: form.start_time === '' ? null : form.start_time,
      burned_calories_kcal: form.burned_calories_kcal === ''
        ? null
        : Number(form.burned_calories_kcal),
      intensity: form.intensity === '' ? null : form.intensity,
      memo: form.memo === '' ? null : form.memo,
    }

    try {
      await axios.put(
        `/api/exercise-diaries/${exerciseDiaryId}`,
        requestBody,
        { withCredentials: true },
      )
      window.location.href = `/?page=exercise_diaries&exercise_diary_id=${exerciseDiaryId}`
    } catch (requestError) {
      if (requestError.response?.status === 400) {
        setError('입력한 운동 기록 정보를 확인해 주세요.')
      } else if (requestError.response?.status === 404) {
        setError('운동 기록, 회원 또는 운동 종류를 찾을 수 없습니다.')
      } else if (requestError.response?.status === 409) {
        setError('운동 기록을 수정할 수 없습니다.')
      } else {
        setError('운동 기록 수정 중 오류가 발생했습니다.')
      }
    } finally {
      setSubmitting(false)
    }
  }

  if (loading) {
    return <p>운동 기록 정보를 불러오는 중입니다.</p>
  }

  if (!form) {
    return <p>{error}</p>
  }

  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <section>
      <h1>운동 기록 수정</h1>
      {error && <p>{error}</p>}
      <form onSubmit={handleSubmit}>
        
        <p><label>운동 번호<input type="number" name="exercise_id" min="1" value={form.exercise_id} onChange={handleChange} required /></label></p>
        <p><label>운동 날짜<input type="date" name="exercise_date" value={form.exercise_date} onChange={handleChange} required /></label></p>
        <p><label>시작 시각<input type="datetime-local" name="start_time" value={form.start_time} onChange={handleChange} /></label></p>
        <p><label>운동 시간(분)<input type="number" name="duration_min" min="1" value={form.duration_min} onChange={handleChange} required /></label></p>
        <p><label>소모 열량(kcal)<input type="number" name="burned_calories_kcal" min="0" max="999999.99" step="0.01" value={form.burned_calories_kcal} onChange={handleChange} /></label></p>
        <p>
          <label>
            강도
            <select name="intensity" value={form.intensity} onChange={handleChange}>
              <option value="">선택 안 함</option>
              <option value="LOW">낮음</option>
              <option value="MODERATE">보통</option>
              <option value="HIGH">높음</option>
            </select>
          </label>
        </p>
        <p><label>메모<textarea name="memo" value={form.memo} onChange={handleChange} /></label></p>
        <button type="submit" disabled={submitting}>{submitting ? '수정 중...' : '수정'}</button>
        {' '}
        <a href={`/?page=exercise_diaries&exercise_diary_id=${exerciseDiaryId}`}>취소</a>
      </form>
    </section>
  )
}

export default ExerciseDiaryUpdate
