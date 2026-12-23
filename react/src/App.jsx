// 현재 로그인 상태를 확인하고 주소의 page와 mode 조건에 따라 화면을 연결합니다.
import './App.css'
import {useEffect, useState} from 'react'
import Header from './layout/Header.jsx'
import Login from './pages/Login.jsx'
import SignUp from './pages/SignUp.jsx'
import {getCurrentMember} from './api/authApi.js'
import Dashboard from './pages/Dashboard.jsx'
import FoodList from './pages/foods/FoodList.jsx'
import FoodDetail from './pages/foods/FoodDetail.jsx'
import FoodCreate from './pages/foods/FoodCreate.jsx'
import FoodUpdate from './pages/foods/FoodUpdate.jsx'
import FoodDelete from './pages/foods/FoodDelete.jsx'
import MemberFoodList from './pages/foods/member_foods/MemberFoodList.jsx'
import MemberFoodDetail from './pages/foods/member_foods/MemberFoodDetail.jsx'
import MemberFoodCreate from './pages/foods/member_foods/MemberFoodCreate.jsx'
import MemberFoodUpdate from './pages/foods/member_foods/MemberFoodUpdate.jsx'
import MemberFoodDelete from './pages/foods/member_foods/MemberFoodDelete.jsx'
import MealDiaryList from './pages/meal_diaries/MealDiaryList.jsx'
import MealDiaryDetail from './pages/meal_diaries/MealDiaryDetail.jsx'
import MealDiaryCreate from './pages/meal_diaries/MealDiaryCreate.jsx'
import MealDiaryUpdate from './pages/meal_diaries/MealDiaryUpdate.jsx'
import MealDiaryDelete from './pages/meal_diaries/MealDiaryDelete.jsx'
import MealDiaryFoodList from './pages/meal_diaries/meal_diary_foods/MealDiaryFoodList.jsx'
import MealDiaryFoodDetail from './pages/meal_diaries/meal_diary_foods/MealDiaryFoodDetail.jsx'
import MealDiaryFoodCreate from './pages/meal_diaries/meal_diary_foods/MealDiaryFoodCreate.jsx'
import MealDiaryFoodUpdate from './pages/meal_diaries/meal_diary_foods/MealDiaryFoodUpdate.jsx'
import MealDiaryFoodDelete from './pages/meal_diaries/meal_diary_foods/MealDiaryFoodDelete.jsx'
import WaterIntakeList from './pages/water_intakes/WaterIntakeList.jsx'
import WaterIntakeDetail from './pages/water_intakes/WaterIntakeDetail.jsx'
import WaterIntakeCreate from './pages/water_intakes/WaterIntakeCreate.jsx'
import WaterIntakeUpdate from './pages/water_intakes/WaterIntakeUpdate.jsx'
import WaterIntakeDelete from './pages/water_intakes/WaterIntakeDelete.jsx'
import RecipeList from './pages/recipes/RecipeList.jsx'
import RecipeDetail from './pages/recipes/RecipeDetail.jsx'
import RecipeCreate from './pages/recipes/RecipeCreate.jsx'
import RecipeDelete from './pages/recipes/RecipeDelete.jsx'
import RecipeUpdate from './pages/recipes/RecipeUpdate.jsx'
import RecipeIngredientList from './pages/recipes/recipe_ingredients/RecipeIngredientList.jsx'
import RecipeIngredientDetail from './pages/recipes/recipe_ingredients/RecipeIngredientDetail.jsx'
import RecipeIngredientCreate from './pages/recipes/recipe_ingredients/RecipeIngredientCreate.jsx'
import RecipeIngredientUpdate from './pages/recipes/recipe_ingredients/RecipeIngredientUpdate.jsx'
import RecipeIngredientDelete from './pages/recipes/recipe_ingredients/RecipeIngredientDelete.jsx'
import BodyMeasurementList from './pages/body_measurements/BodyMeasurementList.jsx'
import BodyMeasurementDetail from './pages/body_measurements/BodyMeasurementDetail.jsx'
import BodyMeasurementUpdate from './pages/body_measurements/BodyMeasurementUpdate.jsx'
import BodyMeasurementCreate from './pages/body_measurements/BodyMeasurementCreate.jsx'
import BodyMeasurementDelete from './pages/body_measurements/BodyMeasurementDelete.jsx'
import HealthGoalCreate from './pages/health_goals/HealthGoalCreate.jsx'
import HealthGoalDetail from './pages/health_goals/HealthGoalDetail.jsx'
import HealthGoalDelete from './pages/health_goals/HealthGoalDelete.jsx'
import HealthGoalList from './pages/health_goals/HealthGoalList.jsx'
import HealthGoalUpdate from './pages/health_goals/HealthGoalUpdate.jsx'
import MemberCreate from './pages/members/MemberCreate.jsx'
import MemberDelete from './pages/members/MemberDelete.jsx'
import MemberDetail from './pages/members/MemberDetail.jsx'
import MemberList from './pages/members/MemberList.jsx'
import MemberUpdate from './pages/members/MemberUpdate.jsx'
import ExerciseList from './pages/exercise_diaries/exercises/ExerciseList.jsx'
import ExerciseDetail from './pages/exercise_diaries/exercises/ExerciseDetail.jsx'
import ExerciseCreate from './pages/exercise_diaries/exercises/ExerciseCreate.jsx'
import ExerciseUpdate from './pages/exercise_diaries/exercises/ExerciseUpdate.jsx'
import ExerciseDelete from './pages/exercise_diaries/exercises/ExerciseDelete.jsx'
import ExerciseDiaryList from './pages/exercise_diaries/ExerciseDiaryList.jsx'
import ExerciseDiaryDetail from './pages/exercise_diaries/ExerciseDiaryDetail.jsx'
import ExerciseDiaryCreate from './pages/exercise_diaries/ExerciseDiaryCreate.jsx'
import ExerciseDiaryUpdate from './pages/exercise_diaries/ExerciseDiaryUpdate.jsx'
import ExerciseDiaryDelete from './pages/exercise_diaries/ExerciseDiaryDelete.jsx'
import ExerciseSetRecordList from './pages/exercise_diaries/exercise_set_records/ExerciseSetRecordList.jsx'
import ExerciseSetRecordDetail from './pages/exercise_diaries/exercise_set_records/ExerciseSetRecordDetail.jsx'
import ExerciseSetRecordCreate from './pages/exercise_diaries/exercise_set_records/ExerciseSetRecordCreate.jsx'
import ExerciseSetRecordUpdate from './pages/exercise_diaries/exercise_set_records/ExerciseSetRecordUpdate.jsx'
import ExerciseSetRecordDelete from './pages/exercise_diaries/exercise_set_records/ExerciseSetRecordDelete.jsx'
import ExerciseRoutineList from './pages/exercise_routines/ExerciseRoutineList.jsx'
import ExerciseRoutineDetail from './pages/exercise_routines/ExerciseRoutineDetail.jsx'
import ExerciseRoutineCreate from './pages/exercise_routines/ExerciseRoutineCreate.jsx'
import ExerciseRoutineUpdate from './pages/exercise_routines/ExerciseRoutineUpdate.jsx'
import ExerciseRoutineDelete from './pages/exercise_routines/ExerciseRoutineDelete.jsx'
import ExerciseRoutineItemList from './pages/exercise_routines/exercise_routine_items/ExerciseRoutineItemList.jsx'
import ExerciseRoutineItemDetail from './pages/exercise_routines/exercise_routine_items/ExerciseRoutineItemDetail.jsx'
import ExerciseRoutineItemCreate from './pages/exercise_routines/exercise_routine_items/ExerciseRoutineItemCreate.jsx'
import ExerciseRoutineItemUpdate from './pages/exercise_routines/exercise_routine_items/ExerciseRoutineItemUpdate.jsx'
import ExerciseRoutineItemDelete from './pages/exercise_routines/exercise_routine_items/ExerciseRoutineItemDelete.jsx'

function App() {
  // 현재 주소의 쿼리 문자열에서 화면 모드나 조회할 기록 번호를 읽습니다.
  const searchParams = new URLSearchParams(window.location.search)
  const page = searchParams.get('page')
  const notice = searchParams.get('notice')
  const notices = { created: '등록했습니다.', updated: '수정했습니다.', deleted: '삭제했습니다.' }
  // 로그인 회원 정보와 인증 확인 상태를 관리합니다.
  const [session, setSession] = useState({loading: true, member: null, error: ''})

  // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
  useEffect(() => {
    if (page === 'login' || page === 'signup') return
    let request

    // 기존 요청을 취소하고 세션 회원 정보를 서버에 다시 요청합니다.
    function checkSession() {
      request?.abort()
      // 화면 이동이나 조건 변경 시 이전 요청을 취소하기 위해 사용합니다.
      const currentRequest = new AbortController()
      request = currentRequest
      setSession({loading: true, member: null, error: ''})
      getCurrentMember(currentRequest.signal)
        .then(({data}) => {
          if (!currentRequest.signal.aborted) setSession({loading: false, member: data, error: ''})
        })
        .catch((exception) => {
          if (currentRequest.signal.aborted) return
          const status = exception.response?.status
          setSession({loading: false, member: null,
            error: status === 401 || status === 404 ? '' : '로그인 상태를 확인하지 못했습니다.'})
        })
    }

    // 뒤로 가기로 복원된 페이지에서 세션을 다시 확인합니다.
    function handlePageShow(event) {
      // 로그아웃 후 뒤로 가기로 복원된 페이지도 세션을 다시 확인합니다.
      if (event.persisted) checkSession()
    }

    checkSession()
    window.addEventListener('pageshow', handlePageShow)
    return () => {
      request?.abort()
      window.removeEventListener('pageshow', handlePageShow)
    }
  }, [page])

  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <>
      <Header isAuthenticated={!session.loading && !!session.member && page !== 'login' && page !== 'signup'} />
      <div className="app-content">
        {Object.hasOwn(notices, notice) && <p role="status">{notices[notice]}</p>}
        <AppContent session={session} />
      </div>
    </>
  )
}

// URL의 페이지·상세 번호·CRUD 모드에 맞춰 기존 화면을 선택합니다. 본인 정보는 인증된 회원을 사용합니다.
function AppContent({session}) {
  // 현재 주소의 쿼리 문자열에서 화면 모드나 조회할 기록 번호를 읽습니다.
  const searchParams = new URLSearchParams(window.location.search)
  const mode = searchParams.get('mode')
  const page = searchParams.get('page')
  const memberId = searchParams.get('member_id')
  const goalId = searchParams.get('goal_id')
  const measurementId = searchParams.get('measurement_id')
  const foodId = searchParams.get('food_id')
  const section = searchParams.get('section')
  const memberFoodId = searchParams.get('member_food_id')
  const mealDiaryId = searchParams.get('meal_diary_id')
  const mealDiaryFoodId = searchParams.get('meal_diary_food_id')
  const waterIntakeId = searchParams.get('water_intake_id')
  const recipeId = searchParams.get('recipe_id')
  const recipeIngredientId = searchParams.get('recipe_ingredient_id')
  const exerciseId = searchParams.get('exercise_id')
  const exerciseDiaryId = searchParams.get('exercise_diary_id')
  const exerciseSetRecordId = searchParams.get('exercise_set_record_id')
  const routineId = searchParams.get('routine_id')
  const routineItemId = searchParams.get('routine_item_id')

  if (page === 'signup') return <SignUp />
  if (page === 'login') return <Login />
  // 인증 확인 중에는 대기 화면을 표시하고, 인증되지 않은 사용자는 로그인 화면으로 연결합니다.
  if (session.loading) return <p role="status">로그인 상태를 확인하는 중입니다.</p>
  if (session.error) return <p role="alert">{session.error} <a href="/?page=login">로그인</a></p>
  if (!session.member) return <Login />

  if (searchParams.size === 0) {
    return <Dashboard member={session.member} />
  }

  if (
    searchParams.get('page') === 'exercise_routines'
    && section === 'exercise_routine_items'
  ) {
    if (mode === 'create') {
      return <ExerciseRoutineItemCreate routineId={routineId} />
    }
    if (mode === 'update' && routineItemId) {
      return <ExerciseRoutineItemUpdate itemId={routineItemId} routineId={routineId} />
    }
    if (mode === 'delete' && routineItemId) {
      return <ExerciseRoutineItemDelete itemId={routineItemId} />
    }
    if (routineItemId) {
      return <ExerciseRoutineItemDetail itemId={routineItemId} />
    }
    return <ExerciseRoutineItemList routineId={routineId} />
  }

  // 이 페이지 값의 CRUD 모드와 기록 번호를 기준으로 컴포넌트를 선택합니다.
  if (searchParams.get('page') === 'exercise_routines') {
    if (mode === 'create') {
      return <ExerciseRoutineCreate ownerId={session.member.member_id} />
    }
    if (mode === 'update' && routineId) {
      return <ExerciseRoutineUpdate routineId={routineId} />
    }
    if (mode === 'delete' && routineId) {
      return <ExerciseRoutineDelete routineId={routineId} />
    }
    if (routineId) {
      return <ExerciseRoutineDetail ownerId={session.member.member_id} routineId={routineId} />
    }
    return <ExerciseRoutineList ownerId={session.member.member_id} />
  }

  if (
    searchParams.get('page') === 'exercise_diaries'
    && section === 'exercises'
  ) {
    if (mode === 'create') {
      return <ExerciseCreate ownerId={session.member.member_id} />
    }
    if (mode === 'update' && exerciseId) {
      return <ExerciseUpdate exerciseId={exerciseId} />
    }
    if (mode === 'delete' && exerciseId) {
      return <ExerciseDelete exerciseId={exerciseId} />
    }
    if (exerciseId) {
      return <ExerciseDetail ownerId={session.member.member_id} exerciseId={exerciseId} />
    }
    return <ExerciseList ownerId={session.member.member_id} />
  }

  if (
    searchParams.get('page') === 'exercise_diaries'
    && section === 'exercise_set_records'
  ) {
    if (mode === 'create') {
      return <ExerciseSetRecordCreate exerciseDiaryId={exerciseDiaryId} />
    }
    if (mode === 'update' && exerciseSetRecordId) {
      return <ExerciseSetRecordUpdate recordId={exerciseSetRecordId} />
    }
    if (mode === 'delete' && exerciseSetRecordId) {
      return <ExerciseSetRecordDelete recordId={exerciseSetRecordId} />
    }
    if (exerciseSetRecordId) {
      return <ExerciseSetRecordDetail recordId={exerciseSetRecordId} />
    }
    return <ExerciseSetRecordList exerciseDiaryId={exerciseDiaryId} />
  }

  // 이 페이지 값의 CRUD 모드와 기록 번호를 기준으로 컴포넌트를 선택합니다.
  if (searchParams.get('page') === 'exercise_diaries') {
    if (mode === 'create') {
      return <ExerciseDiaryCreate ownerId={session.member.member_id} />
    }
    if (mode === 'update' && exerciseDiaryId) {
      return <ExerciseDiaryUpdate exerciseDiaryId={exerciseDiaryId} />
    }
    if (mode === 'delete' && exerciseDiaryId) {
      return <ExerciseDiaryDelete exerciseDiaryId={exerciseDiaryId} />
    }
    if (exerciseDiaryId) {
      return <ExerciseDiaryDetail exerciseDiaryId={exerciseDiaryId} />
    }
    return <ExerciseDiaryList ownerId={session.member.member_id} />
  }

  // 이 페이지 값의 CRUD 모드와 기록 번호를 기준으로 컴포넌트를 선택합니다.
  if (searchParams.get('page') === 'recipe_ingredients') {
    if (searchParams.get('mode') === 'create') {
      return <RecipeIngredientCreate recipeId={recipeId} />
    }
    if (searchParams.get('mode') === 'update' && recipeIngredientId) {
      return <RecipeIngredientUpdate recipeIngredientId={recipeIngredientId} recipeId={recipeId} />
    }
    if (searchParams.get('mode') === 'delete' && recipeIngredientId) {
      return <RecipeIngredientDelete recipeIngredientId={recipeIngredientId} recipeId={recipeId} />
    }
    if (recipeIngredientId) {
      return <RecipeIngredientDetail recipeIngredientId={recipeIngredientId} />
    }
    return <RecipeIngredientList />
  }

  // 이 페이지 값의 CRUD 모드와 기록 번호를 기준으로 컴포넌트를 선택합니다.
  if (searchParams.get('page') === 'recipes') {
    if (searchParams.get('mode') === 'create') {
      return <RecipeCreate ownerId={session.member.member_id} />
    }
    if (searchParams.get('mode') === 'delete' && recipeId) {
      return <RecipeDelete recipeId={recipeId} />
    }
    if (searchParams.get('mode') === 'update' && recipeId) {
      return <RecipeUpdate recipeId={recipeId} />
    }
    if (recipeId) {
      return <RecipeDetail ownerId={session.member.member_id} recipeId={recipeId} />
    }
    return <RecipeList ownerId={session.member.member_id} />
  }

  // 이 페이지 값의 CRUD 모드와 기록 번호를 기준으로 컴포넌트를 선택합니다.
  if (searchParams.get('page') === 'water_intakes') {
    if (searchParams.get('mode') === 'create') {
      return <WaterIntakeCreate ownerId={session.member.member_id} />
    }
    if (searchParams.get('mode') === 'update' && waterIntakeId) {
      return <WaterIntakeUpdate waterIntakeId={waterIntakeId} />
    }
    if (searchParams.get('mode') === 'delete' && waterIntakeId) {
      return <WaterIntakeDelete waterIntakeId={waterIntakeId} />
    }
    if (waterIntakeId) {
      return <WaterIntakeDetail waterIntakeId={waterIntakeId} />
    }
    return <WaterIntakeList ownerId={session.member.member_id} />
  }

  // 이 페이지 값의 CRUD 모드와 기록 번호를 기준으로 컴포넌트를 선택합니다.
  if (searchParams.get('page') === 'meal_diaries') {
    if (section === 'meal_diary_foods') {
      if (mode === 'create') {
        return <MealDiaryFoodCreate mealDiaryId={mealDiaryId} />
      }
      if (mode === 'update' && mealDiaryFoodId) {
        return <MealDiaryFoodUpdate mealDiaryFoodId={mealDiaryFoodId} />
      }
      if (mode === 'delete' && mealDiaryFoodId) {
        return <MealDiaryFoodDelete mealDiaryFoodId={mealDiaryFoodId} />
      }
      if (mealDiaryFoodId) {
        return <MealDiaryFoodDetail mealDiaryFoodId={mealDiaryFoodId} />
      }
      return <MealDiaryFoodList />
    }
    if (mode === 'create') {
      return <MealDiaryCreate ownerId={session.member.member_id} />
    }
    if (mode === 'update' && mealDiaryId) {
      return <MealDiaryUpdate mealDiaryId={mealDiaryId} />
    }
    if (mode === 'delete' && mealDiaryId) {
      return <MealDiaryDelete mealDiaryId={mealDiaryId} />
    }
    if (mealDiaryId) {
      return <MealDiaryDetail mealDiaryId={mealDiaryId} />
    }
    return <MealDiaryList ownerId={session.member.member_id} />
  }

  // 이 페이지 값의 CRUD 모드와 기록 번호를 기준으로 컴포넌트를 선택합니다.
  if (searchParams.get('page') === 'foods') {
    if (section === 'member_foods') {
      if (mode === 'create') {
        return <MemberFoodCreate ownerId={session.member.member_id} />
      }
      if (mode === 'update' && memberFoodId) {
        return <MemberFoodUpdate memberFoodId={memberFoodId} />
      }
      if (mode === 'delete' && memberFoodId) {
        return <MemberFoodDelete memberFoodId={memberFoodId} />
      }
      if (memberFoodId) {
        return <MemberFoodDetail memberFoodId={memberFoodId} />
      }
      return <MemberFoodList ownerId={session.member.member_id} />
    }
    if (mode === 'create') {
      return <FoodCreate ownerId={session.member.member_id} />
    }
    if (mode === 'update' && foodId) {
      return <FoodUpdate foodId={foodId} />
    }
    if (mode === 'delete' && foodId) {
      return <FoodDelete foodId={foodId} />
    }
    if (foodId) {
      return <FoodDetail ownerId={session.member.member_id} foodId={foodId} />
    }
    return <FoodList ownerId={session.member.member_id} />
  }

  // 이 페이지 값의 CRUD 모드와 기록 번호를 기준으로 컴포넌트를 선택합니다.
  if (searchParams.get('page') === 'body_measurements') {
    if (mode === 'create') {
      return <BodyMeasurementCreate ownerId={session.member.member_id} />
    }
    if (mode === 'update' && measurementId) {
      return <BodyMeasurementUpdate measurementId={measurementId} />
    }
    if (mode === 'delete' && measurementId) {
      return <BodyMeasurementDelete measurementId={measurementId} />
    }
    if (measurementId) {
      return <BodyMeasurementDetail measurementId={measurementId} />
    }
    return <BodyMeasurementList ownerId={session.member.member_id} />
  }

  // 이 페이지 값의 CRUD 모드와 기록 번호를 기준으로 컴포넌트를 선택합니다.
  if (searchParams.get('page') === 'health_goals') {
    if (mode === 'create') {
      return <HealthGoalCreate ownerId={session.member.member_id} />
    }
    if (mode === 'update' && goalId) {
      return <HealthGoalUpdate goalId={goalId} />
    }
    if (mode === 'delete' && goalId) {
      return <HealthGoalDelete goalId={goalId} />
    }
    if (goalId) {
      return <HealthGoalDetail goalId={goalId} />
    }
    return <HealthGoalList ownerId={session.member.member_id} />
  }

  if (mode === 'create') {
    return <MemberCreate />
  }

  if (mode === 'update' && memberId) {
    return <MemberUpdate memberId={session.member.member_id} />
  }

  if (mode === 'delete' && memberId) {
    return <MemberDelete memberId={session.member.member_id} />
  }

  if (memberId) {
    return <MemberDetail memberId={session.member.member_id} />
  }

  return <MemberList member={session.member} />
}

export default App
