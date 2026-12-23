// 신체 측정 기존 기록을 불러온 뒤 수정한 입력값을 저장합니다.
import axios from 'axios'
import { useEffect, useState } from 'react'

const emptyForm = {
  member_id: '',
  measured_date: '',
  weight_kg: '',
  body_fat_percent: '',
  muscle_mass_kg: '',
  memo: '',
}

function BodyMeasurementUpdate({ measurementId }) {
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
    const fetchBodyMeasurement = async () => {
      try {
        const response = await axios.get(`/api/body-measurements/${measurementId}`, {
          withCredentials: true,
        })
        const bodyMeasurement = response.data
        setForm({
          member_id: bodyMeasurement.member_id ?? '',
          measured_date: bodyMeasurement.measured_date ?? '',
          weight_kg: bodyMeasurement.weight_kg ?? '',
          body_fat_percent: bodyMeasurement.body_fat_percent ?? '',
          muscle_mass_kg: bodyMeasurement.muscle_mass_kg ?? '',
          memo: bodyMeasurement.memo ?? '',
        })
      } catch {
        setError('신체 측정 정보를 불러오지 못했습니다.')
      } finally {
        setLoading(false)
      }
    }

    fetchBodyMeasurement()
  }, [measurementId])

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
      await axios.put(`/api/body-measurements/${measurementId}`, requestData, {
        withCredentials: true,
      })
      window.location.href = `/?page=body_measurements&measurement_id=${measurementId}` + '&notice=updated'
    } catch (exception) {
      const status = exception.response?.status
      setError(status === 400 ? '입력값을 확인해 주세요.' : status === 404 ? '대상 기록을 찾을 수 없습니다.' : status === 409 ? '중복 또는 관련 기록 때문에 처리할 수 없습니다.' : '신체 측정 정보를 수정하지 못했습니다.')
      setSubmitting(false)
    }
  }

  if (loading) {
    return <p>신체 측정 정보를 불러오는 중입니다.</p>
  }

  if (!form.member_id) return <p role="alert">{error || '수정할 기록이 없습니다.'}</p>

  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <section>
      <h1>신체 측정 수정</h1>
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
          {submitting ? '수정 중...' : '수정'}
        </button>
      </form>
      <a href={`/?page=body_measurements&measurement_id=${measurementId}`}>취소 · 상세조회로</a>
    </section>
  )
}

export default BodyMeasurementUpdate
