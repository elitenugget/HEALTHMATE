// 수분 섭취 목록을 불러와 표시하고 필요한 상세·등록 화면을 연결합니다.
import { useEffect, useState } from 'react'
import { getWaterIntakesByDate, waterIntakeListUrl } from '../../api/waterIntakeApi.js'

function WaterIntakeList({ownerId}) {
  // 현재 주소의 쿼리 문자열에서 화면 모드나 조회할 기록 번호를 읽습니다.
  const params = new URLSearchParams(window.location.search)
  const [today] = useState(() => new Date().toLocaleDateString('sv-SE'))
  const memberId = String(ownerId)
  // 현재 선택한 조회 날짜입니다.
  const [date, setDate] = useState(() => params.get('date') || today)
  // 현재 조회 조건에 대한 조회 결과를 저장합니다.
  const [result, setResult] = useState(null)
  const validMember = Number.isSafeInteger(Number(memberId)) && Number(memberId) > 0

  // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
  useEffect(() => {
    if (!validMember || !date) return
    // 화면 이동이나 조건 변경 시 이전 요청을 취소하기 위해 사용합니다.
    const request = new AbortController()
    getWaterIntakesByDate(memberId, date, request.signal)
      .then(({ data }) => {
        if (!request.signal.aborted) setResult({ memberId, date, data })
      })
      .catch((exception) => {
        if (request.signal.aborted) return
        const error = exception.response?.status === 404
          ? '회원을 찾을 수 없습니다.'
          : '수분 섭취 목록을 불러오지 못했습니다. 조회 날짜를 확인해 주세요.'
        setResult({ memberId, date, error })
      })
    return () => request.abort()
  }, [validMember, memberId, date])

  const current = result?.memberId === memberId && result?.date === date ? result : null
  const records = [...(current?.data ?? [])]
    .sort((first, second) => second.intake_at.localeCompare(first.intake_at) || second.water_intake_id - first.water_intake_id)
  const listUrl = waterIntakeListUrl(validMember ? memberId : '', date)

  // 현재 조회 날짜에 일수를 더하거나 빼서 이전·다음 날짜로 이동합니다.
  function moveDate(days) {
    if (!date) return
    const day = new Date(`${date}T00:00:00`)
    day.setDate(day.getDate() + days)
    setDate(day.toLocaleDateString('sv-SE'))
  }

  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <section className="water-intake">
      <div className="water-intake__heading">
        <h1>수분 섭취</h1>
        <a href={`${listUrl}&mode=create`}>+ 섭취 기록 등록</a>
      </div>
      <div className="water-intake__dates">
        <button type="button" disabled={!date} onClick={() => moveDate(-1)}>이전</button>
        <input type="date" aria-label="기록 날짜" value={date} onChange={(event) => setDate(event.target.value)} />
        <button type="button" disabled={!date} onClick={() => moveDate(1)}>다음</button>
        <button type="button" onClick={() => setDate(today)}>오늘</button>
      </div>
      {current?.data && (
        <div className="water-intake__summary">
          <p>섭취 기록 {records.length}건</p>
        </div>
      )}
      {validMember && date === today && (
        <div className="water-intake__quick">
          <h2>빠른 수분 섭취 등록</h2>
          <div>
            {[200, 300, 500].map((amount) => (
              <a key={amount} href={`${listUrl}&mode=create&intake_ml=${amount}`}>+ {amount} mL</a>
            ))}
          </div>
        </div>
      )}
      {validMember && date && !current && <p role="status">기록을 불러오는 중입니다.</p>}
      {current?.error && <p role="alert">{current.error}</p>}
      {!validMember && <p>로그인 상태를 확인해 주세요.</p>}
      {validMember && !date && <p>조회 날짜를 선택하세요.</p>}
      {current?.data && (
        <div className="water-intake__records">
          <div className="water-intake__records-heading">
            <h2>수분 섭취 기록</h2>
            <time dateTime={date}>{date}</time>
          </div>
          {records.length === 0 ? <p>해당 날짜에 등록된 수분 섭취 기록이 없습니다.</p> : (
            <table>
              <thead><tr><th scope="col">섭취 시각</th><th scope="col">섭취량</th><th scope="col">관리</th></tr></thead>
              <tbody>
                {records.map((record) => {
                  const detailUrl = `${listUrl}&water_intake_id=${record.water_intake_id}`
                  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
                  return (
                    <tr key={record.water_intake_id}>
                      <td><a href={detailUrl} aria-label={`${record.intake_at.slice(11, 16)} 섭취 기록 자세히 보기`}>{record.intake_at.slice(11, 16)}</a></td>
                      <td>{record.intake_ml.toLocaleString('ko-KR')} mL</td>
                      <td><a href={`${detailUrl}&mode=update`}>수정</a> <a href={`${detailUrl}&mode=delete`}>삭제</a></td>
                    </tr>
                  )
                })}
              </tbody>
            </table>
          )}
        </div>
      )}
    </section>
  )
}

export default WaterIntakeList
