// 운동 세트 기록 목록을 불러와 표시하고 필요한 상세·등록 화면을 연결합니다.
import axios from 'axios'
import { useEffect, useState } from 'react'

function ExerciseSetRecordList({ exerciseDiaryId }) {
  // 조회한 기록 목록을 저장합니다.
  const [records, setRecords] = useState([])
  // 데이터 조회 중인지 나타냅니다.
  const [loading, setLoading] = useState(true)
  // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
  const [error, setError] = useState('')

  // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
  useEffect(() => {
    axios.get('/api/exercise-set-records', { withCredentials: true })
      .then((response) => setRecords(response.data))
      .catch(() => setError('운동 세트 기록 목록을 불러오지 못했습니다.'))
      .finally(() => setLoading(false))
  }, [])

  if (loading) return <p>운동 세트 기록 목록을 불러오는 중입니다.</p>
  if (error) return <p>{error}</p>

  const displayedRecords = exerciseDiaryId
    ? records.filter((record) => String(record.exercise_diary_id) === String(exerciseDiaryId))
    : records

  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <section>
      <h1>운동 세트 기록 목록</h1>
      <p><a href={`/?page=exercise_diaries&section=exercise_set_records&mode=create${exerciseDiaryId ? `&exercise_diary_id=${exerciseDiaryId}` : ''}`}>세트 기록 등록</a></p>
      {displayedRecords.length === 0 ? <p>등록된 운동 세트 기록이 없습니다.</p> : (
        <table>
          <thead><tr><th>번호</th><th>운동 기록 번호</th><th>세트</th><th>반복</th><th>중량(kg)</th><th>휴식(초)</th><th>생성 시각</th></tr></thead>
          <tbody>{displayedRecords.map((record) => (
            <tr key={record.exercise_set_record_id}>
              <td><a href={`/?page=exercise_diaries&section=exercise_set_records&exercise_set_record_id=${record.exercise_set_record_id}`}>{record.exercise_set_record_id}</a></td>
              <td>{record.exercise_diary_id}</td><td>{record.set_number}</td><td>{record.repetitions}</td>
              <td>{record.weight_kg ?? '-'}</td><td>{record.rest_seconds ?? '-'}</td><td>{record.created_at}</td>
            </tr>
          ))}</tbody>
        </table>
      )}
    </section>
  )
}

export default ExerciseSetRecordList
