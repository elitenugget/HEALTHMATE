// 수분 섭취 삭제 대상과 확인 화면을 표시하고 삭제 성공 후 연결된 화면으로 돌아갑니다.
import axios from 'axios'
import {useState} from 'react'
import {waterIntakeListUrl} from '../../api/waterIntakeApi.js'

function WaterIntakeDelete({waterIntakeId}) {
    // 현재 주소의 쿼리 문자열에서 화면 모드나 조회할 기록 번호를 읽습니다.
    const params = new URLSearchParams(window.location.search)
    const listUrl = waterIntakeListUrl(params.get('member_id'), params.get('date'))
    // 삭제 요청 중에는 중복 클릭을 막는 상태입니다.
    const [deleting, setDeleting] = useState(false)
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')

    // 사용자의 삭제 확인을 거쳐 서버에 삭제 요청을 보냅니다.
    const handleDelete = async () => {
        setError('')
        setDeleting(true)
        try {
            await axios.delete(`/api/water-intakes/${waterIntakeId}`, {withCredentials: true})
            window.location.href = listUrl
        } catch {
            setError('수분 섭취 기록을 삭제하지 못했습니다.')
            setDeleting(false)
        }
    }

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>수분 섭취 삭제</h1>
            <p>수분 섭취 번호 {waterIntakeId}번 기록을 삭제하시겠습니까?</p>
            {error && <p>{error}</p>}
            <button type="button" disabled={deleting} onClick={handleDelete}>
                {deleting ? '삭제 중...' : '삭제'}
            </button>
            <p><a href={`${listUrl}&water_intake_id=${waterIntakeId}`}>상세 화면으로</a></p>
        </section>
    )
}

export default WaterIntakeDelete
