// 운동 기록 삭제 대상과 확인 화면을 표시하고 삭제 성공 후 연결된 화면으로 돌아갑니다.
import axios from 'axios'
import { useEffect, useState } from 'react'

function ExerciseDiaryDelete({ exerciseDiaryId }) {
  // 조회한 운동 기록을 저장합니다.
  const [exerciseDiary, setExerciseDiary] = useState(null)
  // 데이터 조회 중인지 나타냅니다.
  const [loading, setLoading] = useState(true)
  // 삭제 요청 중에는 중복 클릭을 막는 상태입니다.
  const [deleting, setDeleting] = useState(false)
  // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
  const [error, setError] = useState('')

  // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
  useEffect(() => {
    // API로 필요한 데이터을 조회하고 화면 상태에 반영합니다.
    const fetchExerciseDiary = async () => {
      try {
        const response = await axios.get(
          `/api/exercise-diaries/${exerciseDiaryId}`,
          { withCredentials: true },
        )
        setExerciseDiary(response.data)
      } catch (requestError) {
        if (requestError.response?.status === 404) {
          setError('해당 운동 기록을 찾을 수 없습니다.')
        } else {
          setError('운동 기록 정보를 불러오지 못했습니다.')
        }
      } finally {
        setLoading(false)
      }
    }

    fetchExerciseDiary()
  }, [exerciseDiaryId])

  // 사용자의 삭제 확인을 거쳐 서버에 삭제 요청을 보냅니다.
  const handleDelete = async () => {
    if (!window.confirm('이 운동 기록과 세트 기록을 삭제하시겠습니까?')) {
      return
    }

    setDeleting(true)
    setError('')
    try {
      await axios.delete(`/api/exercise-diaries/${exerciseDiaryId}`, {
        withCredentials: true,
      })
      window.location.href = `/?page=exercise_diaries&member_id=${exerciseDiary.member_id}&exercise_date=${exerciseDiary.exercise_date}`
    } catch (requestError) {
      if (requestError.response?.status === 404) {
        setError('해당 운동 기록을 찾을 수 없습니다.')
      } else if (requestError.response?.status === 409) {
        setError('연관 데이터로 인해 운동 기록을 삭제할 수 없습니다.')
      } else {
        setError('운동 기록 삭제 중 오류가 발생했습니다.')
      }
    } finally {
      setDeleting(false)
    }
  }

  if (loading) {
    return <p>운동 기록 정보를 불러오는 중입니다.</p>
  }

  if (!exerciseDiary) {
    return <p>{error}</p>
  }

  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <section>
      <h1>운동 기록 삭제</h1>
      {error && <p>{error}</p>}
      <p>
        {exerciseDiary.exercise_date}의 운동 기록을 삭제하시겠습니까?
      </p>
      <p>연결된 운동 세트 기록도 함께 삭제됩니다.</p>
      <button type="button" onClick={handleDelete} disabled={deleting}>
        {deleting ? '삭제 중...' : '삭제'}
      </button>
      {' '}
      <a href={`/?page=exercise_diaries&exercise_diary_id=${exerciseDiaryId}`}>
        취소
      </a>
    </section>
  )
}

export default ExerciseDiaryDelete
