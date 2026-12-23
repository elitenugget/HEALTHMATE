// 운동 종류 삭제 대상과 확인 화면을 표시하고 삭제 성공 후 연결된 화면으로 돌아갑니다.
import axios from 'axios'
import { useEffect, useState } from 'react'

function ExerciseDelete({ exerciseId }) {
  // 조회한 운동 종류 정보를 저장합니다.
  const [exercise, setExercise] = useState(null)
  // 데이터 조회 중인지 나타냅니다.
  const [loading, setLoading] = useState(true)
  // 삭제 요청 중에는 중복 클릭을 막는 상태입니다.
  const [deleting, setDeleting] = useState(false)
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
          setError('운동 종류 정보를 불러오지 못했습니다.')
        }
      } finally {
        setLoading(false)
      }
    }

    fetchExercise()
  }, [exerciseId])

  // 사용자의 삭제 확인을 거쳐 서버에 삭제 요청을 보냅니다.
  const handleDelete = async () => {
    if (!window.confirm('이 운동 종류를 삭제하시겠습니까?')) {
      return
    }

    setDeleting(true)
    setError('')
    try {
      await axios.delete(`/api/exercises/${exerciseId}`, {
        withCredentials: true,
      })
      window.location.href = '/?page=exercise_diaries&section=exercises'
    } catch (requestError) {
      if (requestError.response?.status === 404) {
        setError('해당 운동 종류를 찾을 수 없습니다.')
      } else if (requestError.response?.status === 409) {
        setError('기본 제공 데이터이거나 운동 기록·루틴에서 사용 중인 운동은 삭제할 수 없습니다.')
      } else {
        setError('운동 종류 삭제 중 오류가 발생했습니다.')
      }
    } finally {
      setDeleting(false)
    }
  }

  if (loading) {
    return <p>운동 종류 정보를 불러오는 중입니다.</p>
  }

  if (!exercise) {
    return <p>{error}</p>
  }

  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <section>
      <h1>운동 종류 삭제</h1>
      {error && <p>{error}</p>}
      <p>
        {exercise.exercise_name} 운동 종류를 삭제하시겠습니까?
      </p>
      <button type="button" onClick={handleDelete} disabled={deleting}>
        {deleting ? '삭제 중...' : '삭제'}
      </button>
      {' '}
      <a href={`/?page=exercise_diaries&section=exercises&exercise_id=${exerciseId}`}>
        취소
      </a>
    </section>
  )
}

export default ExerciseDelete
