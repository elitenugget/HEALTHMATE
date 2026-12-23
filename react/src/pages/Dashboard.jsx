// 로그인 회원의 건강 목표, 오늘의 기록, 최근 신체 측정 및 주요 메뉴를 표시합니다.
import { useState } from 'react'
import { logout } from '../api/authApi.js'
import { getMealsByMember } from '../api/mealDiaryApi.js'
import { getExerciseDiaries } from '../api/exerciseDiaryApi.js'
import { getWaterIntakesByDate } from '../api/waterIntakeApi.js'
import { getLatestBodyMeasurement } from '../api/bodyMeasurementApi.js'
import { getHealthGoalsByMember } from '../api/healthGoalApi.js'

const goalTypes = { WEIGHT: '체중', CALORIE: '섭취 열량', PROTEIN: '단백질', EXERCISE: '운동' }
const goalStatuses = { ACTIVE: '진행 중', ACHIEVED: '완료', STOPPED: '중단' }

// 목표 종류에 맞는 저장 기록을 찾아 카드에 표시할 정보를 구성합니다.
function getGoalRecord(goal, { date, bodyMeasurement, mealDiaries, exerciseDiaries }) {
  if (goal.goal_type === 'WEIGHT') {
    return bodyMeasurement?.weight_kg == null
      ? '측정 기록 없음'
      : `최근 체중 ${bodyMeasurement.weight_kg} kg · ${bodyMeasurement.measured_date}`
  }
  if (date < goal.start_date || (goal.end_date && date > goal.end_date)) return '오늘은 목표 기간 외입니다.'
  if (goal.goal_type === 'EXERCISE') {
    const latest = exerciseDiaries.at(-1)
    return latest ? `오늘 최근 운동 ${latest.duration_min}분` : '오늘 운동 기록 없음'
  }
  if (goal.goal_type === 'CALORIE' || goal.goal_type === 'PROTEIN') {
    return mealDiaries.length ? '오늘 식단 기록 있음' : '오늘 식단 기록 없음'
  }
  return ''
}

function Dashboard({member}) {
  const memberId = member.member_id
  const [loggingOut, setLoggingOut] = useState(false)
  const [logoutError, setLogoutError] = useState('')
  const [dashboard, setDashboard] = useState(null)
  // 데이터 조회 중인지 나타냅니다.
  const [loading, setLoading] = useState(false)
  const [message, setMessage] = useState('조회 버튼을 눌러 오늘의 기록을 확인하세요.')

  const themes = [
    {
      name: '건강 목표',
      description: '개인 건강 목표를 조회하고 관리합니다.',
      href: '/?page=health_goals',
    },
    {
      name: '신체 측정',
      description: '체중, 체지방률, 근육량 기록을 관리합니다.',
      href: '/?page=body_measurements',
    },
    {
      name: '음식',
      description: '음식 기준 정보와 개인 음식을 관리합니다.',
      href: '/?page=foods',
    },
    {
      name: '식단 기록',
      description: '날짜별 식단과 섭취 음식을 관리합니다.',
      href: '/?page=meal_diaries',
    },
    {
      name: '수분 섭취',
      description: '수분 섭취 시각과 용량을 기록합니다.',
      href: '/?page=water_intakes',
    },
    {
      name: '레시피',
      description: '레시피와 레시피 재료를 관리합니다.',
      href: '/?page=recipes',
    },
    {
      name: '운동 기록',
      description: '개인 운동 기록과 세트 기록을 관리합니다.',
      href: '/?page=exercise_diaries',
    },
    {
      name: '운동 루틴',
      description: '반복 운동 루틴과 구성 운동을 관리합니다.',
      href: '/?page=exercise_routines',
    },
  ]

  // 서버에 로그아웃을 요청하고 성공하면 로그인 화면으로 이동합니다.
  async function handleLogout() {
    if (loggingOut) return
    setLoggingOut(true)
    setLogoutError('')
    try {
      await logout()
      window.location.href = '/?page=login'
    } catch {
      setLogoutError('로그아웃하지 못했습니다. 다시 시도해 주세요.')
      setLoggingOut(false)
    }
  }

  // 각 건강 기록 API를 조회하여 대시보드에 필요한 데이터를 상태로 저장합니다.
  const loadDashboard = async (event) => {
    event.preventDefault()

    const selectedMemberId = Number(memberId)
    if (!Number.isSafeInteger(selectedMemberId) || selectedMemberId <= 0) {
      setMessage('로그인 상태를 확인해 주세요.')
      return
    }

    setLoading(true)
    setMessage('')
    setDashboard(null)
    const today = new Date()
    const date = today.toLocaleDateString('sv-SE')

    try {
      const [meals, exercise, water, body, goals] = await Promise.all([
        getMealsByMember(selectedMemberId, date),
        getExerciseDiaries(selectedMemberId, date),
        getWaterIntakesByDate(selectedMemberId, date),
        getLatestBodyMeasurement(selectedMemberId),
        getHealthGoalsByMember(selectedMemberId),
      ])
      setDashboard({
        date,
        memberId: selectedMemberId,
        mealDiaries: meals.data,
        exerciseDiaries: exercise.data,
        waterIntakes: water.data,
        bodyMeasurement: body.data || null,
        goals: goals.data,
      })
    } catch (error) {
      setMessage(error.response?.status === 404
        ? '회원을 찾을 수 없습니다.'
        : '대시보드 기록을 불러오지 못했습니다.')
    } finally {
      setLoading(false)
    }
  }

  const { mealDiaries = [], exerciseDiaries = [],
    waterIntakes = [], bodyMeasurement, goals = [] } = dashboard ?? {}

  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <main>
      <header>
        <h1>HEALTHMATE</h1>
        <p>{member.name}님의 건강 기록과 식단, 운동 정보를 한곳에서 관리하세요.</p>
        <button type="button" onClick={handleLogout} disabled={loggingOut}>{loggingOut ? '로그아웃 중...' : '로그아웃'}</button>
        {logoutError && <p role="alert">{logoutError}</p>}
      </header>

      <section aria-labelledby="personal-dashboard">
        <h2 id="personal-dashboard">개인별 오늘의 기록</h2>
        <form onSubmit={loadDashboard}>
          <button type="submit" disabled={loading}>
            {loading ? '조회 중...' : '조회'}
          </button>
        </form>

        {message && <p>{message}</p>}

        {dashboard && (
          <article>
            <h3>건강 목표</h3>
            {goals.length === 0 ? <p>등록된 건강 목표가 없습니다.</p> : (
              <ul>
                {goals.map((goal) => (
                  <li key={goal.goal_id}>
                    {goalTypes[goal.goal_type]} 목표 {goal.target_value} {goal.target_unit} · {goalStatuses[goal.goal_status]}
                    {' / '}{getGoalRecord(goal, dashboard)}
                  </li>
                ))}
              </ul>
            )}
          </article>
        )}

        <article>
          <h3>오늘의 식단 기록</h3>
          {mealDiaries.length === 0 ? (
            <p>오늘의 식단 기록이 없습니다.</p>
          ) : (
            <ul>
              {mealDiaries.map((mealDiary) => (
                <li key={mealDiary.meal_diary_id}>
                  {({BREAKFAST: '아침', LUNCH: '점심', DINNER: '저녁', SNACK: '간식'})[mealDiary.meal_type]} / {mealDiary.meal_time?.slice(11, 16) || '시간 미입력'}
                </li>
              ))}
            </ul>
          )}
        </article>

        <article>
          <h3>오늘의 운동 기록</h3>
          {exerciseDiaries.length === 0 ? (
            <p>오늘의 운동 기록이 없습니다.</p>
          ) : (
            <ul>
              {exerciseDiaries.map((exerciseDiary) => (
                <li key={exerciseDiary.exercise_diary_id}>
                  운동 번호 {exerciseDiary.exercise_id} / {exerciseDiary.duration_min}분
                </li>
              ))}
            </ul>
          )}
        </article>

        <article>
          <h3>오늘의 수분 섭취</h3>
          {waterIntakes.length === 0 ? (
            <p>오늘의 수분 섭취 기록이 없습니다.</p>
          ) : (
            <ul>
              {waterIntakes.map((waterIntake) => (
                <li key={waterIntake.water_intake_id}>
                  {waterIntake.intake_at?.slice(11, 16)} / {waterIntake.intake_ml} mL
                </li>
              ))}
            </ul>
          )}
        </article>

        <article>
          <h3>최근 신체 측정</h3>
          {bodyMeasurement ? (
            <dl>
              <dt>측정일</dt>
              <dd>{bodyMeasurement.measured_date}</dd>
              <dt>체중</dt>
              <dd>{bodyMeasurement.weight_kg == null ? '-' : `${bodyMeasurement.weight_kg} kg`}</dd>
              <dt>체지방률</dt>
              <dd>{bodyMeasurement.body_fat_percent == null ? '-' : `${bodyMeasurement.body_fat_percent}%`}</dd>
              <dt>골격근량</dt>
              <dd>{bodyMeasurement.muscle_mass_kg == null ? '-' : `${bodyMeasurement.muscle_mass_kg} kg`}</dd>
            </dl>
          ) : (
            <p>신체 측정 기록이 없습니다.</p>
          )}
          {dashboard && (
            <>
              <a href={`/?page=body_measurements&member_id=${dashboard.memberId}`}>신체 측정 자세히 보기</a>
            </>
          )}
        </article>
      </section>

      <section aria-labelledby="healthmate-themes">
        <h2 id="healthmate-themes">주요 건강 관리</h2>
        <ul>
          {themes.map((theme) => (
            <li key={theme.href}>
              <h3>{theme.name}</h3>
              <p>{theme.description}</p>
              <a href={`${theme.href}&member_id=${memberId}`}>{theme.name} 바로가기</a>
            </li>
          ))}
        </ul>
      </section>

      <section aria-labelledby="member-management">
        <h2 id="member-management">프로필</h2>
        <a href="/?page=members">프로필 조회</a>
      </section>
    </main>
  )
}

export default Dashboard
