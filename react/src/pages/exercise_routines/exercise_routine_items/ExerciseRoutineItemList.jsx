// 루틴 구성 운동 목록을 불러와 표시하고 필요한 상세·등록 화면을 연결합니다.
import axios from 'axios'
import {useEffect, useState} from 'react'

function ExerciseRoutineItemList({routineId}) {
    // 조회한 구성 항목 목록을 저장합니다.
    const [items, setItems] = useState([]);
    // 데이터 조회 중인지 나타냅니다.
    const [loading, setLoading] = useState(true);
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')
    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        axios.get('/api/exercise-routine-items', {withCredentials: true}).then((r) => setItems(r.data)).catch(() => setError('루틴 구성 목록을 불러오지 못했습니다.')).finally(() => setLoading(false))
    }, [])
    if (loading) return <p>루틴 구성 목록을 불러오는 중입니다.</p>;
    if (error) return <p>{error}</p>
    const shown = routineId ? items.filter((item) => String(item.routine_id) === String(routineId)) : items
    return <section><h1>운동 루틴 구성 목록</h1><p><a
        href={`/?page=exercise_routines&section=exercise_routine_items&mode=create${routineId ? `&routine_id=${routineId}` : ''}`}>루틴
        운동 등록</a></p>{shown.length === 0 ? <p>등록된 루틴 운동이 없습니다.</p> : <table>
        <thead>
        <tr>
            <th>번호</th>
            <th>루틴</th>
            <th>운동</th>
            <th>순서</th>
            <th>목표 세트</th>
            <th>목표 반복</th>
            <th>목표 시간</th>
            <th>목표 중량</th>
        </tr>
        </thead>
        <tbody>{shown.map((item) => <tr key={item.routine_item_id}>
            <td><a
                href={`/?page=exercise_routines&section=exercise_routine_items&routine_item_id=${item.routine_item_id}`}>{item.routine_item_id}</a>
            </td>
            <td>{item.routine_id}</td>
            <td>{item.exercise_id}</td>
            <td>{item.display_order}</td>
            <td>{item.target_sets ?? '-'}</td>
            <td>{item.target_repetitions ?? '-'}</td>
            <td>{item.target_duration_min ?? '-'}</td>
            <td>{item.target_weight_kg ?? '-'}</td>
        </tr>)}</tbody>
    </table>}</section>
}

export default ExerciseRoutineItemList
