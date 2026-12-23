// 회원 삭제 대상과 확인 화면을 표시하고 삭제 성공 후 연결된 화면으로 돌아갑니다.
import axios from 'axios'
import {useEffect, useState} from 'react'

function MemberDelete({memberId}) {
    // 조회한 회원 정보를 저장합니다.
    const [member, setMember] = useState(null)
    // 데이터 조회 중인지 나타냅니다.
    const [loading, setLoading] = useState(true)
    // 삭제 요청 중에는 중복 클릭을 막는 상태입니다.
    const [deleting, setDeleting] = useState(false)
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
                setError('삭제할 회원 정보를 불러오지 못했습니다.')
            } finally {
                setLoading(false)
            }
        }

        fetchMember()
    }, [memberId])

    // 사용자의 삭제 확인을 거쳐 서버에 삭제 요청을 보냅니다.
    const handleDelete = async () => {
        const confirmed = window.confirm('이 회원을 삭제하시겠습니까?')
        if (!confirmed) {
            return
        }

        setDeleting(true)
        setError('')
        try {
            await axios.delete(`/api/members/${memberId}`, {
                withCredentials: true,
            })
            window.location.href = '/?page=login'
        } catch {
            setError('회원을 삭제하지 못했습니다.')
            setDeleting(false)
        }
    }

    if (loading) {
        return <p>회원 정보를 불러오는 중입니다.</p>
    }

    if (!member) {
        return <p>{error || '회원 정보가 없습니다.'}</p>
    }

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>회원 삭제</h1>
            <p>
                {member.name} ({member.login_id}) 회원을 삭제합니다.
            </p>
            {error && <p>{error}</p>}
            <button type="button" onClick={handleDelete} disabled={deleting}>
                {deleting ? '삭제 중...' : '삭제'}
            </button>
            <a href={`/?member_id=${memberId}`}>취소</a>
        </section>
    )
}

export default MemberDelete
