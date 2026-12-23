// 기존 HEALTHMATE 서버 API에 요청을 보내는 Axios 함수 모음입니다.
import axios from 'axios'

// 운동 기록 번호에 해당하는 세트 목록을 요청합니다.
export function getSetsByDiary(exerciseDiaryId, signal) {
  return axios.get('/api/exercise-set-records/by-diary', {
    params: { exercise_diary_id: exerciseDiaryId },
    withCredentials: true,
    signal,
  })
}
