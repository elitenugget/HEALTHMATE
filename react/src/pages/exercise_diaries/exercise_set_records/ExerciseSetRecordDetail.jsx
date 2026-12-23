// 운동 세트 기록 기록 한 건을 조회해 상세 정보와 관리 버튼을 표시합니다.
import axios from 'axios'
import { useEffect, useState } from 'react'

function ExerciseSetRecordDetail({ recordId }) {
  // 조회한 운동 또는 기타 기록 정보를 저장합니다.
  const [record, setRecord] = useState(null)
  // 데이터 조회 중인지 나타냅니다.
  const [loading, setLoading] = useState(true)
  // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
  const [error, setError] = useState('')

  // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
  useEffect(() => {
    axios.get(`/api/exercise-set-records/${recordId}`, { withCredentials: true })
      .then((response) => setRecord(response.data))
      .catch((requestError) => setError(requestError.response?.status === 404 ? '해당 세트 기록을 찾을 수 없습니다.' : '세트 기록을 불러오지 못했습니다.'))
      .finally(() => setLoading(false))
  }, [recordId])

  if (loading) return <p>운동 세트 기록을 불러오는 중입니다.</p>
  if (error) return <p>{error}</p>
  if (!record) return null

  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <section>
      <h1>운동 세트 기록 상세</h1>
      <dl>
        <dt>기록 번호</dt><dd>{record.exercise_set_record_id}</dd>
        <dt>운동 기록 번호</dt><dd>{record.exercise_diary_id}</dd>
        <dt>세트 번호</dt><dd>{record.set_number}</dd>
        <dt>반복 횟수</dt><dd>{record.repetitions}</dd>
        <dt>중량(kg)</dt><dd>{record.weight_kg ?? '-'}</dd>
        <dt>휴식(초)</dt><dd>{record.rest_seconds ?? '-'}</dd>
        <dt>생성 시각</dt><dd>{record.created_at}</dd>
      </dl>
      <p>
        <a href={`/?page=exercise_diaries&section=exercise_set_records&mode=update&exercise_set_record_id=${recordId}`}>수정</a>
        {' | '}<a href={`/?page=exercise_diaries&section=exercise_set_records&mode=delete&exercise_set_record_id=${recordId}`}>삭제</a>
        {' | '}<a href="/?page=exercise_diaries&section=exercise_set_records">목록으로</a>
      </p>
    </section>
  )
}

export default ExerciseSetRecordDetail
