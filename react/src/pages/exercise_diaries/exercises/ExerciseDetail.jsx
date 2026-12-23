// 운동 종류 기록 한 건을 조회해 상세 정보와 관리 버튼을 표시합니다.
import axios from 'axios'
import { useEffect, useState } from 'react'

function ExerciseDetail({ exerciseId, ownerId }) {
  // 조회한 운동 종류 정보를 저장합니다.
  const [exercise, setExercise] = useState(null)
  // 데이터 조회 중인지 나타냅니다.
  const [loading, setLoading] = useState(true)
  // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
  const [error, setError] = useState('')

  // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
  useEffect(() => {
    // API로 필요한 데이터을 조회하고 화면 상태에 반영합니다.
    const fetchExercise = async () => {
      try {
        const response = await axios.get(`/api/exercises/${exerciseId}`, {
          withCredentials: true,
        })
        setExercise(response.data)
      } catch (requestError) {
        if (requestError.response?.status === 404) {
          setError('해당 운동 종류를 찾을 수 없습니다.')
        } else {
          setError('운동 종류 상세 정보를 불러오지 못했습니다.')
        }
      } finally {
        setLoading(false)
      }
    }

    fetchExercise()
  }, [exerciseId])

  if (loading) {
    return <p>운동 종류 상세 정보를 불러오는 중입니다.</p>
  }

  if (error) {
    return <p>{error}</p>
  }

  if (!exercise) {
    return null
  }

  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <section>
      <h1>운동 종류 상세</h1>
      <dl>
        <dt>운동 번호</dt>
        <dd>{exercise.exercise_id}</dd>
        <dt>운동명</dt>
        <dd>{exercise.exercise_name}</dd>
        <dt>분류</dt>
        <dd>{exercise.exercise_category}</dd>
        <dt>MET</dt>
        <dd>{exercise.met_value ?? '-'}</dd>
        <dt>기본 운동 시간(분)</dt>
        <dd>{exercise.default_duration_min ?? '-'}</dd>
        <dt>설명</dt>
        <dd>{exercise.description ?? '-'}</dd>
        <dt>공개 여부</dt>
        <dd>{exercise.is_public ? '공개' : '비공개'}</dd>
        <dt>생성 시각</dt>
        <dd>{exercise.created_at}</dd>
        <dt>수정 시각</dt>
        <dd>{exercise.updated_at}</dd>
      </dl>
      <p>
        {exercise.created_by_member_id === ownerId && <a href={`/?page=exercise_diaries&section=exercises&mode=update&exercise_id=${exercise.exercise_id}`}>
          수정
        </a>}
            {exercise.created_by_member_id === ownerId && ' | '}
        {exercise.created_by_member_id === ownerId && <a href={`/?page=exercise_diaries&section=exercises&mode=delete&exercise_id=${exercise.exercise_id}`}>
          삭제
        </a>}
            {exercise.created_by_member_id === ownerId && ' | '}
        <a href="/?page=exercise_diaries&section=exercises">목록으로</a>
      </p>
    </section>
  )
}

export default ExerciseDetail
