// 신체 측정 기록 한 건을 조회해 상세 정보와 관리 버튼을 표시합니다.
import axios from 'axios'
import { useEffect, useState } from 'react'

function BodyMeasurementDetail({ measurementId }) {
  const [bodyMeasurement, setBodyMeasurement] = useState(null)
  // 데이터 조회 중인지 나타냅니다.
  const [loading, setLoading] = useState(true)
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
        setBodyMeasurement(response.data)
      } catch {
        setError('신체 측정 상세 정보를 불러오지 못했습니다.')
      } finally {
        setLoading(false)
      }
    }

    fetchBodyMeasurement()
  }, [measurementId])

  if (loading) {
    return <p>신체 측정 상세 정보를 불러오는 중입니다.</p>
  }

  if (error) {
    return <p>{error}</p>
  }

  if (!bodyMeasurement) {
    return <p>신체 측정 정보가 없습니다.</p>
  }

  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <section>
      <h1>신체 측정 상세 정보</h1>
      <dl>
        <dt>측정일</dt>
        <dd>{bodyMeasurement.measured_date}</dd>
        <dt>체중(kg)</dt>
        <dd>{bodyMeasurement.weight_kg ?? '-'}</dd>
        <dt>체지방률(%)</dt>
        <dd>{bodyMeasurement.body_fat_percent ?? '-'}</dd>
        <dt>근육량(kg)</dt>
        <dd>{bodyMeasurement.muscle_mass_kg ?? '-'}</dd>
        <dt>메모</dt>
        <dd>{bodyMeasurement.memo ?? '-'}</dd>
        <dt>생성 시각</dt>
        <dd>{bodyMeasurement.created_at}</dd>
      </dl>
      <a href={`/?page=body_measurements&mode=update&measurement_id=${bodyMeasurement.measurement_id}`}>
        신체 측정 수정
      </a>
      {' | '}
      <a href={`/?page=body_measurements&mode=delete&measurement_id=${bodyMeasurement.measurement_id}`}>
        신체 측정 삭제
      </a>
      {' | '}
      <a href={`/?page=body_measurements&member_id=${bodyMeasurement.member_id}`}>목록으로</a>
    </section>
  )
}

export default BodyMeasurementDetail
