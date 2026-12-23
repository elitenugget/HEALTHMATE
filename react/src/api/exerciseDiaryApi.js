// 기존 HEALTHMATE 서버 API에 요청을 보내는 Axios 함수 모음입니다.
import axios from 'axios'

// 서버에서 조회할 수 있는 운동 종류 목록을 요청합니다.
export function getExercises(signal) {
  return axios.get('/api/exercises', { withCredentials: true, signal })
}

// 회원 번호와 선택 날짜에 맞는 운동 기록을 요청합니다.
export function getExerciseDiaries(memberId, date, signal) {
  return axios.get('/api/exercise-diaries/by-member', {
    params: { member_id: memberId, exercise_date: date },
    withCredentials: true,
    signal,
  })
}

// 회원의 오늘 운동 기록을 요청합니다.
export function getTodayExerciseDiaries(memberId) {
  return axios.get('/api/exercise-diaries/today', {
    params: { member_id: memberId },
  })
}
