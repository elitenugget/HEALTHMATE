// 운동 루틴 목록을 불러와 표시하고 필요한 상세·등록 화면을 연결합니다.
import { CatalogSearch } from '../foods/FoodList.jsx'

function ExerciseRoutineList({ownerId}) {
    return <section><h1>운동 루틴 목록</h1><CatalogSearch ownerId={ownerId} endpoint="/api/exercise-routines/search" searchLabel="루틴명 검색"
        afterSearchForm={(memberId) => <p><a href={`/?page=exercise_routines&mode=create&member_id=${encodeURIComponent(memberId)}`}>운동 루틴 등록</a></p>}>
        {(routines) => (
        <table>
        <thead>
        <tr>
            <th>번호</th>
            <th>루틴명</th>
            <th>설명</th>
            <th>공개</th>
        </tr>
        </thead>
        <tbody>{routines.map((routine) => <tr key={routine.routine_id}>
            <td><a href={`/?page=exercise_routines&routine_id=${routine.routine_id}`}>{routine.routine_id}</a></td>
            <td>{routine.routine_name}</td>
            <td>{routine.description ?? '-'}</td>
            <td>{routine.is_public ? '공개' : '비공개'}</td>
        </tr>)}</tbody>
    </table>
        )}
      </CatalogSearch></section>
}

export default ExerciseRoutineList
