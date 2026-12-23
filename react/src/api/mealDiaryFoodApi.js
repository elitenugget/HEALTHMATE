// 기존 HEALTHMATE 서버 API에 요청을 보내는 Axios 함수 모음입니다.
import axios from 'axios'

// 회원 번호와 식단 기록 번호로 해당 식단의 섭취 음식 목록을 요청합니다.
export function getFoodsByDiary(mealDiaryId, memberId, signal) {
  return axios.get('/api/meal-diary-foods/by-diary', {
    params: { meal_diary_id: mealDiaryId, member_id: memberId },
    withCredentials: true,
    signal,
  })
}
