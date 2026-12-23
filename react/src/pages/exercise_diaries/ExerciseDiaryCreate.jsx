// 운동 기록 입력값을 받아 등록 요청을 보내고 성공 후 해당 화면으로 이동합니다.
import axios from 'axios'
import { useEffect, useState } from 'react'

import { getExercises } from '../../api/exerciseDiaryApi.js'

function ExerciseDiaryCreate({ownerId}) {
  // 폼 입력값입니다. 각 입력창은 이 상태를 사용합니다.
  const [form, setForm] = useState(() => ({
    member_id: String(ownerId),
    exercise_id: '',
    exercise_date: new Date().toLocaleDateString('sv-SE'),
    start_time: '',
    duration_min: '',
    burned_calories_kcal: '',
    intensity: '',
    memo: '',
  }))
  // 저장 요청 중에는 중복 제출을 막는 상태입니다.
  const [submitting, setSubmitting] = useState(false)
  // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
  const [error, setError] = useState('')
  // 조회한 운동 목록을 저장합니다.
  const [exercises, setExercises] = useState([])
  // 검색창에 입력한 검색어입니다.
  const [keyword, setKeyword] = useState('')
  const [catalogError, setCatalogError] = useState('')

  // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
  useEffect(() => {
    // 화면 이동이나 조건 변경 시 이전 요청을 취소하기 위해 사용합니다.
    const request = new AbortController()
    getExercises(request.signal).then(({ data }) => setExercises(data)).catch(() => {
      if (!request.signal.aborted) setCatalogError('운동 목록을 불러오지 못했습니다.')
    })
    return () => request.abort()
  }, [])

  const search = keyword.trim().toLowerCase()
  const matches = exercises.filter((exercise) => exercise.exercise_name.toLowerCase().includes(search))
  const selected = exercises.find((exercise) => String(exercise.exercise_id) === form.exercise_id)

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
      const response = await axios.post('/api/exercise-diaries', requestBody, {
        withCredentials: true,
      })
      window.location.href = `/?page=exercise_diaries&exercise_diary_id=${response.data.exercise_diary_id}`
    } catch (requestError) {
      if (requestError.response?.status === 400) {
        setError('입력한 운동 기록 정보를 확인해 주세요.')
      } else if (requestError.response?.status === 404) {
        setError('회원 또는 운동 종류를 찾을 수 없습니다.')
      } else if (requestError.response?.status === 409) {
        setError('운동 기록을 등록할 수 없습니다.')
      } else {
        setError('운동 기록 등록 중 오류가 발생했습니다.')
      }
    } finally {
      setSubmitting(false)
    }
  }

  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <section>
      <h1>운동 기록 등록</h1>
      {error && <p>{error}</p>}
      <form onSubmit={handleSubmit}>
        
        <label>운동명 검색<input type="search" value={keyword} onChange={(event) => setKeyword(event.target.value)} /></label>
        {catalogError && <p role="alert">{catalogError}</p>}
        {!catalogError && search && matches.length === 0 && <p>검색 결과가 없습니다.</p>}
        <label>운동 선택
          <select name="exercise_id" value={form.exercise_id} onChange={handleChange} required>
            <option value="">운동을 선택하세요</option>
            {selected && !matches.includes(selected) && <option value={selected.exercise_id}>{selected.exercise_name}</option>}
            {matches.map((exercise) => <option key={exercise.exercise_id} value={exercise.exercise_id}>{exercise.exercise_name}</option>)}
          </select>
        </label>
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
        <button type="submit" disabled={submitting || !form.exercise_id}>{submitting ? '등록 중...' : '등록'}</button>
        {' '}
        <a href="/?page=exercise_diaries">취소</a>
      </form>
    </section>
  )
}

export default ExerciseDiaryCreate
