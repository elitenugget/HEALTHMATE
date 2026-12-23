// 수분 섭취 기존 기록을 불러온 뒤 수정한 입력값을 저장합니다.
import axios from 'axios'
import { useEffect, useState } from 'react'
import { waterIntakeListUrl } from '../../api/waterIntakeApi.js'

function WaterIntakeUpdate({ waterIntakeId }) {
  // 현재 주소의 쿼리 문자열에서 화면 모드나 조회할 기록 번호를 읽습니다.
  const params = new URLSearchParams(window.location.search)
  const returnDate = params.get('date')
  const listUrl = waterIntakeListUrl(params.get('member_id'), returnDate)
  const detailUrl = `${listUrl}&water_intake_id=${waterIntakeId}`
  // 폼 입력값입니다. 각 입력창은 이 상태를 사용합니다.
  const [form, setForm] = useState({ member_id: '', intake_at: '', intake_ml: '', memo: '' })
  // 데이터 조회 중인지 나타냅니다.
  const [loading, setLoading] = useState(true)
  // 저장 요청 중에는 중복 제출을 막는 상태입니다.
  const [submitting, setSubmitting] = useState(false)
  // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
  const [error, setError] = useState('')

  // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
  useEffect(() => {
    // API로 필요한 데이터을 조회하고 화면 상태에 반영합니다.
    const fetchWaterIntake = async () => {
      try {
        const response = await axios.get(`/api/water-intakes/${waterIntakeId}`, { withCredentials: true })
        setForm({
          member_id: response.data.member_id,
          intake_at: response.data.intake_at?.slice(0, 16) || '',
          intake_ml: response.data.intake_ml,
          memo: response.data.memo || '',
        })
      } catch {
        setError('수분 섭취 정보를 불러오지 못했습니다.')
      } finally {
        setLoading(false)
      }
    }
    fetchWaterIntake()
  }, [waterIntakeId])

  // 입력창의 name과 value를 사용해 해당 폼 상태만 갱신합니다.
  const handleChange = (event) => {
    const { name, value } = event.target
    setForm((previous) => ({ ...previous, [name]: value }))
  }

  // 폼의 기본 제출 동작을 처리하고 입력값을 API 요청 형식으로 전달합니다.
  const handleSubmit = async (event) => {
    event.preventDefault()
    setError('')
    setSubmitting(true)
    try {
      await axios.put(`/api/water-intakes/${waterIntakeId}`, {
        member_id: Number(form.member_id),
        intake_at: form.intake_at,
        intake_ml: Number(form.intake_ml),
        memo: form.memo || null,
      }, { withCredentials: true })
      window.location.href = returnDate ? listUrl : detailUrl
    } catch {
      setError('수분 섭취 기록을 수정하지 못했습니다.')
    } finally {
      setSubmitting(false)
    }
  }

  if (loading) return <p>수분 섭취 정보를 불러오는 중입니다.</p>

  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <section>
      <h1>수분 섭취 수정</h1>
      {error && <p>{error}</p>}
      <form onSubmit={handleSubmit}>
        
        <p><label>섭취 시각 <input type="datetime-local" name="intake_at" required value={form.intake_at} onChange={handleChange} /></label></p>
        <p><label>섭취량(ml) <input type="number" name="intake_ml" min="1" max="9999999999" required value={form.intake_ml} onChange={handleChange} /></label></p>
        <p><label>메모 <input type="text" name="memo" maxLength="200" value={form.memo} onChange={handleChange} /></label></p>
        <button type="submit" disabled={submitting}>{submitting ? '수정 중...' : '수정'}</button>
      </form>
      <p><a href={detailUrl}>상세 화면으로</a></p>
    </section>
  )
}

export default WaterIntakeUpdate
