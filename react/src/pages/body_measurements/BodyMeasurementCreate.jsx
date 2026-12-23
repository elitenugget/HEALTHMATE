// 신체 측정 입력값을 받아 등록 요청을 보내고 성공 후 해당 화면으로 이동합니다.
import axios from 'axios'
import { useState } from 'react'

const initialForm = {
  member_id: '',
  measured_date: '',
  weight_kg: '',
  body_fat_percent: '',
  muscle_mass_kg: '',
  memo: '',
}

function BodyMeasurementCreate({ownerId}) {
  // 폼 입력값입니다. 각 입력창은 이 상태를 사용합니다.
  const [form, setForm] = useState(() => ({
        ...initialForm,
        member_id: String(ownerId),
        measured_date: new Date().toLocaleDateString('sv-SE'),
    }))
  // 저장 요청 중에는 중복 제출을 막는 상태입니다.
  const [submitting, setSubmitting] = useState(false)
  // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
  const [error, setError] = useState('')

  // 입력창의 name과 value를 사용해 해당 폼 상태만 갱신합니다.
  const handleChange = (event) => {
    const { name, value } = event.target
    setForm((currentForm) => ({ ...currentForm, [name]: value }))
  }

  // 선택 숫자 입력값이 비어 있으면 null, 값이 있으면 숫자로 변환합니다.
  const toOptionalNumber = (value) => (value === '' ? null : Number(value))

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
      weight_kg: toOptionalNumber(form.weight_kg),
      body_fat_percent: toOptionalNumber(form.body_fat_percent),
      muscle_mass_kg: toOptionalNumber(form.muscle_mass_kg),
      memo: form.memo || null,
    }

    try {
      const response = await axios.post('/api/body-measurements', requestData, {
        withCredentials: true,
      })
      window.location.href = `/?page=body_measurements&measurement_id=${response.data.measurement_id}` + '&notice=created'
    } catch (exception) {
      const status = exception.response?.status
      setError(status === 400 ? '입력값을 확인해 주세요.' : status === 404 ? '대상 기록을 찾을 수 없습니다.' : status === 409 ? '중복 또는 관련 기록 때문에 처리할 수 없습니다.' : '신체 측정 기록을 등록하지 못했습니다.')
      setSubmitting(false)
    }
  }

  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <section>
      <h1>신체 측정 등록</h1>
      {error && <p role="alert">{error}</p>}
      <p>필수 입력 항목은 *로 표시됩니다.</p>
            <form onSubmit={handleSubmit}>
        
        <label>
          측정일 *
          <input type="date" name="measured_date" value={form.measured_date} onChange={handleChange} required />
        </label>
        <label>
          체중(kg)
          <input type="number" min="0.01" max="999.99" step="0.01" name="weight_kg" value={form.weight_kg} onChange={handleChange} />
        </label>
        <label>
          체지방률(%)
          <input type="number" min="0.01" max="999.99" step="0.01" name="body_fat_percent" value={form.body_fat_percent} onChange={handleChange} />
        </label>
        <label>
          근육량(kg)
          <input type="number" min="0.01" max="999.99" step="0.01" name="muscle_mass_kg" value={form.muscle_mass_kg} onChange={handleChange} />
        </label>
        <label>
          메모
          <textarea name="memo" maxLength="500" value={form.memo} onChange={handleChange} />
        </label>
        <button type="submit" disabled={submitting}>
          {submitting ? '등록 중...' : '등록'}
        </button>
      </form>
      <a href={`/?page=body_measurements&member_id=${encodeURIComponent(form.member_id)}`}>취소 · 목록으로</a>
    </section>
  )
}

export default BodyMeasurementCreate
