// 기존 HEALTHMATE 서버 API에 요청을 보내는 Axios 함수 모음입니다.
import axios from 'axios'

// 로그인 회원의 오늘 수분 기록을 조회합니다.
export function getTodayWaterIntakes(memberId) {
  return axios.get('/api/water-intakes/today', {
    params: { member_id: memberId },
  })
}

// 로그인 회원의 선택 날짜 수분 기록을 조회합니다.
export function getWaterIntakesByDate(memberId, date, signal) {
  return axios.get('/api/water-intakes/by-date', {
    params: { member_id: memberId, date },
    withCredentials: true,
    signal,
  })
}

// 회원 번호와 조회 날짜를 포함하여 수분 목록 복귀 주소를 만듭니다.
export function waterIntakeListUrl(memberId, date) {
  const params = new URLSearchParams({ page: 'water_intakes' })
  if (memberId) params.set('member_id', memberId)
  if (date) params.set('date', date)
  return `/?${params}`
}
