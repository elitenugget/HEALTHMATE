// 기존 HEALTHMATE 서버 API에 요청을 보내는 Axios 함수 모음입니다.
import axios from 'axios'

// 회원별 또는 선택 상태에 해당하는 건강 목표를 조회합니다.
export function getHealthGoalsByMember(memberId, goalStatus, signal) {
  return axios.get('/api/health-goals/by-member', {
    params: { member_id: memberId, goal_status: goalStatus || undefined },
    withCredentials: true,
    signal,
  })
}
