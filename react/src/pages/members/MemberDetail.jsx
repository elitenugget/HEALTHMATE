// 회원 기록 한 건을 조회해 상세 정보와 관리 버튼을 표시합니다.
import axios from 'axios'
import {useEffect, useState} from 'react'

function MemberDetail({memberId}) {
    // 조회한 회원 정보를 저장합니다.
    const [member, setMember] = useState(null)
    // 데이터 조회 중인지 나타냅니다.
    const [loading, setLoading] = useState(true)
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')

    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        // API로 필요한 데이터을 조회하고 화면 상태에 반영합니다.
        const fetchMember = async () => {
            try {
                const response = await axios.get(`/api/members/${memberId}`, {
                    withCredentials: true,
                })
                setMember(response.data)
            } catch {
                setError('회원 상세 정보를 불러오지 못했습니다.')
            } finally {
                setLoading(false)
            }
        }

        fetchMember()
    }, [memberId])

    if (loading) {
        return <p>회원 상세 정보를 불러오는 중입니다.</p>
    }

    if (error) {
        return <p>{error}</p>
    }

    if (!member) {
        return <p>회원 정보가 없습니다.</p>
    }

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>{member.name}님의 프로필</h1>
            <dl>

                <dt>로그인 아이디</dt>
                <dd>{member.login_id}</dd>
                <dt>이름</dt>
                <dd>{member.name}</dd>

                <dt>생년월일</dt>
                <dd>{member.birth_date ?? '-'}</dd>
                <dt>성별</dt>
                <dd>{member.gender ?? '-'}</dd>
                <dt>키</dt>
                <dd>{member.height_cm ?? '-'}</dd>
                <dt>현재 체중</dt>
                <dd>{member.current_weight_kg ?? '-'}</dd>
                <dt>활동 수준</dt>
                <dd>{member.activity_level ?? '-'}</dd>

                <dt>체중 단위</dt>
                <dd>{member.weight_unit}</dd>
                <dt>길이 단위</dt>
                <dd>{member.length_unit}</dd>
                <dt>언어</dt>
                <dd>{member.language_code}</dd>
                <dt>가입 시각</dt>
                <dd>{member.created_at}</dd>

            </dl>
            <a href={`/?mode=update&member_id=${member.member_id}`}>회원 정보 수정</a>
            {' | '}
            <a href={`/?mode=delete&member_id=${member.member_id}`}>회원 삭제</a>
            {' | '}
            <a href="/?page=members">프로필 조회로</a>
        </section>
    )
}

export default MemberDetail
