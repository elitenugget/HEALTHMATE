// 회원 목록을 불러와 표시하고 필요한 상세·등록 화면을 연결합니다.
import MemberDetail from './MemberDetail.jsx'

function MemberList({member}) {
  return <MemberDetail memberId={member.member_id} />
}

export default MemberList
