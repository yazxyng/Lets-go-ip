import { useState } from 'react'
import { request, saveToken } from '../../api.js'
import Goal from '../Goal/Goal.jsx'
import RecoveryCode from '../RecoveryCode/RecoveryCode.jsx'
import Signup from './Signup.jsx'

const EMPTY_FORM = {
  loginId: '', password: '', passwordConfirm: '', name: '', year: '', month: '', day: '', region: '', email: '',
  termsAgreed: null,
  // 중복 확인을 마친 값. 확인한 뒤 고치면 다시 확인해야 한다.
  checkedLoginId: '', checkedEmail: '',
}

/** 가입 정보 → 목표 정하기 → 복구 코드. 비밀번호가 남지 않도록 주소나 저장소가 아닌 여기에만 둔다. */
function SignupFlow() {
  const [step, setStep] = useState('signup')
  const [form, setForm] = useState(EMPTY_FORM)
  const [recoveryCode, setRecoveryCode] = useState('')

  const join = async (goal) => {
    const response = await request('POST', '/users', {
      loginId: form.loginId,
      password: form.password,
      name: form.name,
      birthDate: `${form.year}-${form.month}-${form.day}`,
      region: form.region,
      email: form.email,
      termsAgreed: form.termsAgreed,
      ...goal,
    })
    saveToken(response.token)
    setRecoveryCode(response.recoveryCode)
    setForm(EMPTY_FORM)
    setStep('done')
    window.scrollTo(0, 0)
  }

  const move = (next) => {
    setStep(next)
    window.scrollTo(0, 0)
  }

  if (step === 'done') return <RecoveryCode code={recoveryCode} />
  if (step === 'goal') return <Goal onBack={() => move('signup')} onSubmit={join} />
  return <Signup form={form} setForm={setForm} onNext={() => move('goal')} />
}

export default SignupFlow
