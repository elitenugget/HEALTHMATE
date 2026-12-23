// 기존 HEALTHMATE 서버 API에 요청을 보내는 Axios 함수 모음입니다.
import axios from 'axios'

// 회원 및 선택한 날짜 조건으로 식단 기록을 조회합니다.
export function getMealsByMember(memberId, mealDate, signal) {
  return axios.get('/api/meal-diaries/by-member', {
    params: { member_id: memberId, meal_date: mealDate },
    withCredentials: true,
    signal,
  })
}

// 회원의 오늘 식단 기록을 조회합니다.
export function getTodayMealDiaries(memberId) {
  return axios.get('/api/meal-diaries/today', {
    params: { member_id: memberId },
  })
}
