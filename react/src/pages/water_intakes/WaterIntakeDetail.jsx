// 수분 섭취 기록 한 건을 조회해 상세 정보와 관리 버튼을 표시합니다.
import axios from 'axios'
import {useEffect, useState} from 'react'
import {waterIntakeListUrl} from '../../api/waterIntakeApi.js'

function WaterIntakeDetail({waterIntakeId}) {
    // 조회한 수분 기록을 저장합니다.
    const [waterIntake, setWaterIntake] = useState(null)
    // 데이터 조회 중인지 나타냅니다.
    const [loading, setLoading] = useState(true)
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')

    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        // API로 필요한 데이터을 조회하고 화면 상태에 반영합니다.
        const fetchWaterIntake = async () => {
            try {
                const response = await axios.get(`/api/water-intakes/${waterIntakeId}`, {
                    withCredentials: true,
                })
                setWaterIntake(response.data)
            } catch {
                setError('수분 섭취 상세 정보를 불러오지 못했습니다.')
            } finally {
                setLoading(false)
            }
        }
        fetchWaterIntake()
    }, [waterIntakeId])

    if (loading) return <p>수분 섭취 상세 정보를 불러오는 중입니다.</p>
    if (error) return <p>{error}</p>
    if (!waterIntake) return <p>수분 섭취 기록이 없습니다.</p>

    // 현재 주소의 쿼리 문자열에서 화면 모드나 조회할 기록 번호를 읽습니다.
    const params = new URLSearchParams(window.location.search)
    const listUrl = waterIntakeListUrl(
        params.get('member_id') || waterIntake.member_id,
        params.get('date') || waterIntake.intake_at.slice(0, 10),
    )
    const detailUrl = `${listUrl}&water_intake_id=${waterIntake.water_intake_id}`

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>수분 섭취 상세 정보</h1>
            <dl>
                <dt>수분 섭취 번호</dt>
                <dd>{waterIntake.water_intake_id}</dd>
                <dt>섭취 시각</dt>
                <dd>{waterIntake.intake_at}</dd>
                <dt>섭취량(ml)</dt>
                <dd>{waterIntake.intake_ml}</dd>
                <dt>메모</dt>
                <dd>{waterIntake.memo || '-'}</dd>
                <dt>생성 시각</dt>
                <dd>{waterIntake.created_at}</dd>
            </dl>
            <p><a href={`${detailUrl}&mode=update`}>수정</a></p>
            <p><a href={`${detailUrl}&mode=delete`}>삭제</a></p>
            <a href={listUrl}>수분 섭취 목록으로</a>
        </section>
    )
}

export default WaterIntakeDetail
