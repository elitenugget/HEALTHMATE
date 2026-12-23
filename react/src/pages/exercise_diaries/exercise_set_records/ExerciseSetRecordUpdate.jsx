// 운동 세트 기록 기존 기록을 불러온 뒤 수정한 입력값을 저장합니다.
import axios from 'axios'
import { ExerciseSetContext } from '../ExerciseDiaryDetail.jsx'
import { useEffect, useState } from 'react'

function ExerciseSetRecordUpdate({ recordId }) {
  // 폼 입력값입니다. 각 입력창은 이 상태를 사용합니다.
  const [form, setForm] = useState(null)
  // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
  const [error, setError] = useState('')
  // 데이터 조회 중인지 나타냅니다.
  const [loading, setLoading] = useState(true)
  // 저장 요청 중에는 중복 제출을 막는 상태입니다.
  const [submitting, setSubmitting] = useState(false)
  // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
  useEffect(() => {
    axios.get(`/api/exercise-set-records/${recordId}`, { withCredentials: true })
      .then((response) => setForm({ exercise_diary_id: response.data.exercise_diary_id, set_number: response.data.set_number, repetitions: response.data.repetitions, weight_kg: response.data.weight_kg ?? '', rest_seconds: response.data.rest_seconds ?? '' }))
      .catch(() => setError('운동 세트 기록을 불러오지 못했습니다.')).finally(() => setLoading(false))
  }, [recordId])
  // 입력창 값이 바뀌면 폼의 해당 값만 수정합니다.
  const change = (event) => setForm({ ...form, [event.target.name]: event.target.value })
  // 폼 제출 시 입력값을 정리하여 API 요청을 보냅니다.
  const submit = async (event) => {
    event.preventDefault(); setSubmitting(true); setError('')
    // 서버 DTO가 받는 snake_case 키에 맞춰 전송할 값을 구성합니다.
    const body = { exercise_diary_id: Number(form.exercise_diary_id), set_number: Number(form.set_number), repetitions: Number(form.repetitions), weight_kg: form.weight_kg === '' ? null : Number(form.weight_kg), rest_seconds: form.rest_seconds === '' ? null : Number(form.rest_seconds) }
    try { await axios.put(`/api/exercise-set-records/${recordId}`, body, { withCredentials: true }); window.location.href = '/?page=exercise_diaries&exercise_diary_id=' + form.exercise_diary_id }
    catch (requestError) { const status = requestError.response?.status; setError(status === 400 ? '입력값을 확인해 주세요.' : status === 404 ? '연관 기록을 찾을 수 없습니다.' : status === 409 ? '같은 세트 번호가 이미 존재합니다.' : '수정 중 오류가 발생했습니다.') }
    finally { setSubmitting(false) }
  }
  if (loading) return <p>운동 세트 기록을 불러오는 중입니다.</p>
  if (!form) return <p>{error}</p>
  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <section><h1>운동 세트 기록 수정</h1><ExerciseSetContext exerciseDiaryId={form.exercise_diary_id} />{error && <p>{error}</p>}<form onSubmit={submit}>
      <p><label>세트 번호<input type="number" name="set_number" min="1" value={form.set_number} onChange={change} required /></label></p>
      <p><label>반복 횟수<input type="number" name="repetitions" min="1" value={form.repetitions} onChange={change} required /></label></p>
      <p><label>중량(kg)<input type="number" name="weight_kg" min="0" max="9999.99" step="0.01" value={form.weight_kg} onChange={change} /></label></p>
      <p><label>휴식(초)<input type="number" name="rest_seconds" min="0" value={form.rest_seconds} onChange={change} /></label></p>
      <button type="submit" disabled={submitting}>{submitting ? '수정 중...' : '수정'}</button>{' '}<a href={'/?page=exercise_diaries&exercise_diary_id=' + form.exercise_diary_id}>취소</a>
    </form></section>
  )
}

export default ExerciseSetRecordUpdate
