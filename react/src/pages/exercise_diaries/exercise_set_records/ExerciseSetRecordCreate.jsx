// 운동 세트 기록 입력값을 받아 등록 요청을 보내고 성공 후 해당 화면으로 이동합니다.
import axios from 'axios'
import { ExerciseSetContext } from '../ExerciseDiaryDetail.jsx'
import { useState } from 'react'

function ExerciseSetRecordCreate({ exerciseDiaryId }) {
  // 폼 입력값입니다. 각 입력창은 이 상태를 사용합니다.
  const [form, setForm] = useState({ exercise_diary_id: exerciseDiaryId ?? '', set_number: '', repetitions: '', weight_kg: '', rest_seconds: '' })
  // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
  const [error, setError] = useState('')
  // 저장 요청 중에는 중복 제출을 막는 상태입니다.
  const [submitting, setSubmitting] = useState(false)
  // 입력창 값이 바뀌면 폼의 해당 값만 수정합니다.
  const change = (event) => setForm({ ...form, [event.target.name]: event.target.value })
  // 폼 제출 시 입력값을 정리하여 API 요청을 보냅니다.
  const submit = async (event) => {
    event.preventDefault(); setSubmitting(true); setError('')
    // 서버 DTO가 받는 snake_case 키에 맞춰 전송할 값을 구성합니다.
    const body = { exercise_diary_id: Number(form.exercise_diary_id), set_number: Number(form.set_number), repetitions: Number(form.repetitions), weight_kg: form.weight_kg === '' ? null : Number(form.weight_kg), rest_seconds: form.rest_seconds === '' ? null : Number(form.rest_seconds) }
    try {
      const response = await axios.post('/api/exercise-set-records', body, { withCredentials: true })
      window.location.href = exerciseDiaryId
        ? '/?page=exercise_diaries&exercise_diary_id=' + exerciseDiaryId
        : '/?page=exercise_diaries&section=exercise_set_records&exercise_set_record_id=' + response.data.exercise_set_record_id
    } catch (requestError) {
      const status = requestError.response?.status
      setError(status === 400 ? '입력값을 확인해 주세요.' : status === 404 ? '운동 기록을 찾을 수 없습니다.' : status === 409 ? '같은 세트 번호가 이미 존재합니다.' : '등록 중 오류가 발생했습니다.')
    } finally { setSubmitting(false) }
  }
  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <section><h1>운동 세트 기록 등록</h1><ExerciseSetContext exerciseDiaryId={exerciseDiaryId} />{error && <p>{error}</p>}
      <form onSubmit={submit}>
        {!exerciseDiaryId && <p><label>운동 기록 번호<input type="number" name="exercise_diary_id" min="1" value={form.exercise_diary_id} onChange={change} required /></label></p>}
        <p><label>세트 번호<input type="number" name="set_number" min="1" value={form.set_number} onChange={change} required /></label></p>
        <p><label>반복 횟수<input type="number" name="repetitions" min="1" value={form.repetitions} onChange={change} required /></label></p>
        <p><label>중량(kg)<input type="number" name="weight_kg" min="0" max="9999.99" step="0.01" value={form.weight_kg} onChange={change} /></label></p>
        <p><label>휴식(초)<input type="number" name="rest_seconds" min="0" value={form.rest_seconds} onChange={change} /></label></p>
        <button type="submit" disabled={submitting}>{submitting ? '등록 중...' : '등록'}</button>{' '}<a href={exerciseDiaryId ? '/?page=exercise_diaries&exercise_diary_id=' + exerciseDiaryId : '/?page=exercise_diaries&section=exercise_set_records'}>취소</a>
      </form>
    </section>
  )
}

export default ExerciseSetRecordCreate
