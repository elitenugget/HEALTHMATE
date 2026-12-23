// 기존 HEALTHMATE 서버 API에 요청을 보내는 Axios 함수 모음입니다.
import axios from 'axios'


// 로그인 회원의 신체 측정 전체 목록을 요청합니다.
export function getBodyMeasurements(signal) {
  return axios.get('/api/body-measurements', { withCredentials: true, signal })
}

// 시작일과 종료일을 조건으로 회원의 신체 측정 기록을 요청합니다.
export function getBodyMeasurementsByPeriod(memberId, startDate, endDate, signal) {
  return axios.get('/api/body-measurements/by-period', {
    params: { member_id: memberId, start_date: startDate, end_date: endDate },
    withCredentials: true,
    signal,
  })
}

// 회원 번호를 전달하여 가장 최근의 신체 측정값을 조회합니다.
export function getLatestBodyMeasurement(memberId, signal) {
  return axios.get('/api/body-measurements/latest', {
    params: { member_id: memberId },
    signal,
  })
}
