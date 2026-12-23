// 신체 측정 목록을 불러와 표시하고 필요한 상세·등록 화면을 연결합니다.
import { useEffect, useRef, useState } from 'react'
import { getBodyMeasurements, getBodyMeasurementsByPeriod } from '../../api/bodyMeasurementApi.js'

function BodyMeasurementList({ownerId}) {
  const memberId = String(ownerId)
  const [bodyMeasurements, setBodyMeasurements] = useState([])
  // 데이터 조회 중인지 나타냅니다.
  const [loading, setLoading] = useState(true)
  // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
  const [error, setError] = useState('')
  // 기간 조회를 위한 시작 날짜입니다.
  const [startDate, setStartDate] = useState('')
  // 기간 조회를 위한 종료 날짜입니다.
  const [endDate, setEndDate] = useState('')
  // 기간 조회 결과를 저장합니다.
  const [periodRecords, setPeriodRecords] = useState(null)
  // 기간별 조회가 진행 중인지 나타냅니다.
  const [periodLoading, setPeriodLoading] = useState(false)
  // 기간별 조회의 오류 안내를 저장합니다.
  const [periodError, setPeriodError] = useState('')
  const periodRequest = useRef(null)

  // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
  useEffect(() => {
    // 화면 이동이나 조건 변경 시 이전 요청을 취소하기 위해 사용합니다.
    const request = new AbortController()
    // API로 필요한 목록을 조회하고 화면 상태에 반영합니다.
    const fetchBodyMeasurements = async () => {
      try {
        const response = await getBodyMeasurements(request.signal)
        setBodyMeasurements(response.data)
      } catch {
        if (!request.signal.aborted) setError('신체 측정 목록을 불러오지 못했습니다.')
      } finally {
        if (!request.signal.aborted) setLoading(false)
      }
    }

    fetchBodyMeasurements()
    return () => {
      request.abort()
      periodRequest.current?.abort()
    }
  }, [])
  const records = bodyMeasurements
    .filter((record) => String(record.member_id) === memberId)
    .sort((first, second) => second.measured_date.localeCompare(first.measured_date) || second.measurement_id - first.measurement_id)
  const [latest] = records
  const shownRecords = periodRecords ?? records

  // 기간 선택과 조회 결과를 초기화해 전체 측정 기록으로 복귀합니다.
  function resetPeriod() {
    periodRequest.current?.abort()
    setStartDate('')
    setEndDate('')
    setPeriodRecords(null)
    setPeriodError('')
    setPeriodLoading(false)
  }

  // 날짜를 검증한 뒤 기간별 신체 측정 API를 호출하고 결과를 표시합니다.
  async function searchPeriod(event) {
    event.preventDefault()
    if (!Number.isSafeInteger(Number(memberId)) || Number(memberId) <= 0) {
      setPeriodError('로그인 상태를 확인해 주세요.')
      return
    }
    if (!startDate || !endDate || startDate > endDate) {
      setPeriodError('시작일과 종료일을 입력하고 날짜 순서를 확인해 주세요.')
      return
    }

    // 화면 이동이나 조건 변경 시 이전 요청을 취소하기 위해 사용합니다.
    const request = new AbortController()
    periodRequest.current?.abort()
    periodRequest.current = request
    setPeriodLoading(true)
    setPeriodError('')
    try {
      const { data } = await getBodyMeasurementsByPeriod(memberId, startDate, endDate, request.signal)
      if (!request.signal.aborted) setPeriodRecords(data)
    } catch (exception) {
      if (!request.signal.aborted) {
        const status = exception.response?.status
        if (status === 400) setPeriodError('조회 조건을 확인해 주세요.')
        else if (status === 404) setPeriodError('회원을 찾을 수 없습니다.')
        else setPeriodError('기간별 신체 측정 기록을 불러오지 못했습니다.')
      }
    } finally {
      if (!request.signal.aborted) setPeriodLoading(false)
    }
  }

  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <section>
      <div className="body-measurement-heading">
        <h1>신체 측정</h1>
        <a href={`/?page=body_measurements&mode=create&member_id=${encodeURIComponent(memberId)}`}>+ 측정 기록 등록</a>
      </div>
      <div className="body-measurement-summary" aria-label="최근 신체 측정">
        <div>
          <span>최근 체중</span>
          <strong>{latest?.weight_kg == null ? '—' : `${latest.weight_kg} kg`}</strong>
        </div>
        <div>
          <span>최근 체지방률</span>
          <strong>{latest?.body_fat_percent == null ? '—' : `${latest.body_fat_percent}%`}</strong>
        </div>
        <div>
          <span>최근 골격근량</span>
          <strong>{latest?.muscle_mass_kg == null ? '—' : `${latest.muscle_mass_kg} kg`}</strong>
        </div>
      </div>
      {loading && <p role="status">기록을 불러오는 중입니다.</p>}
      {error && <p role="alert">{error}</p>}
      {!loading && !error && !memberId && <p>로그인 상태를 확인해 주세요.</p>}
      {latest && (
        <div>
          <p>최근 측정 · {latest.measured_date}</p>
        </div>
      )}
      <form className="food-toolbar" onSubmit={searchPeriod}>
        <label>시작일
          <input type="date" name="start_date" value={startDate} onChange={(event) => setStartDate(event.target.value)} />
        </label>
        <label>종료일
          <input type="date" name="end_date" min={startDate || undefined} value={endDate} onChange={(event) => setEndDate(event.target.value)} />
        </label>
        <button type="submit" disabled={periodLoading}>조회</button>
        <button type="button" onClick={resetPeriod}>전체조회</button>
      </form>
      {periodError && <p role="alert">{periodError}</p>}
      {periodLoading && <p role="status">기간별 기록을 불러오는 중입니다.</p>}
      {memberId && !periodLoading && (periodRecords !== null || (!loading && !error)) && (
        <>
          <p>측정 기록 {shownRecords.length}건</p>
          {shownRecords.length === 0 && <p>{periodRecords === null ? '표시할 기록이 없습니다.' : '해당 기간에 등록된 측정 기록이 없습니다.'}</p>}
        </>
      )}
      <div className="food-card-grid">
        {shownRecords.map((record) => (
          <article className="food-card" key={record.measurement_id}>
            <strong>{record.measured_date}</strong><p>체중 {record.weight_kg == null ? '미입력' : `${record.weight_kg} kg`} · 체지방률 {record.body_fat_percent == null ? '미입력' : `${record.body_fat_percent}%`} · 근육량 {record.muscle_mass_kg == null ? '미입력' : `${record.muscle_mass_kg} kg`}</p>
            <a href={`/?page=body_measurements&measurement_id=${record.measurement_id}`}>자세히 보기</a>
          </article>
        ))}
      </div>
    </section>
  )
}

export default BodyMeasurementList
