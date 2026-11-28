import { useState } from 'react';
import {
  Activity,
  AlertTriangle,
  CalendarCheck,
  CheckCircle2,
  ClipboardList,
  CreditCard,
  FileText,
  HeartPulse,
  LogOut,
  PhoneCall,
  Search,
  ShieldCheck,
  Stethoscope,
  UserCheck,
  UserPlus,
  Users,
} from 'lucide-react';
import {
  Admin,
  AnyUser,
  Appointment,
  Department,
  Doctor,
  MedicalRecord,
  Patient,
  Receipt,
  Receptionist,
  RiskLevel,
  Role,
} from '../types/mhcpms';
import { DEMO_CREDENTIALS } from '../data/seedData';

interface PortalSimulatorProps {
  users: AnyUser[];
  setUsers: React.Dispatch<React.SetStateAction<AnyUser[]>>;
  departments: Department[];
  appointments: Appointment[];
  setAppointments: React.Dispatch<React.SetStateAction<Appointment[]>>;
  records: MedicalRecord[];
  setRecords: React.Dispatch<React.SetStateAction<MedicalRecord[]>>;
  receipts: Receipt[];
  setReceipts: React.Dispatch<React.SetStateAction<Receipt[]>>;
}

export function PortalSimulator({
  users,
  setUsers,
  departments,
  appointments,
  setAppointments,
  records,
  setRecords,
  receipts,
  setReceipts,
}: PortalSimulatorProps) {
  const [selectedRole, setSelectedRole] = useState<Role | null>(null);
  const [currentUser, setCurrentUser] = useState<AnyUser | null>(null);
  const [loginEmail, setLoginEmail] = useState('');
  const [loginPassword, setLoginPassword] = useState('');
  const [loginError, setLoginError] = useState('');
  const [bannerMsg, setBannerMsg] = useState('');

  // Active sub-tab inside each dashboard
  const [activeTab, setActiveTab] = useState<string>('');

  // Patient state
  const [bookDept, setBookDept] = useState('Psychiatry');
  const [bookDocId, setBookDocId] = useState('DOC-101');
  const [bookDate, setBookDate] = useState(new Date(Date.now() + 86400000).toISOString().slice(0, 10));
  const [bookSlot, setBookSlot] = useState('10:30 AM');
  const [bookReason, setBookReason] = useState('Routine mental wellness consultation');
  const [selectedRecordId, setSelectedRecordId] = useState<string>('EHR-7001');
  const [stressLevel, setStressLevel] = useState(2);
  const [sleepHours, setSleepHours] = useState('7 - 8 hours (Optimal)');

  // Doctor state
  const [todayOnly, setTodayOnly] = useState(false);
  const [consultPatientId, setConsultPatientId] = useState('MHC-1001');
  const [consultAptId, setConsultAptId] = useState('');
  const [diagnosis, setDiagnosis] = useState('');
  const [assessmentScore, setAssessmentScore] = useState('10');
  const [riskLevel, setRiskLevel] = useState<RiskLevel>('Low');
  const [clinicalNotes, setClinicalNotes] = useState('');
  const [prescription, setPrescription] = useState('');

  // Receptionist state
  const [regName, setRegName] = useState('');
  const [regEmail, setRegEmail] = useState('');
  const [regPhone, setRegPhone] = useState('');
  const [regDob, setRegDob] = useState('1995-06-15');
  const [regBlood, setRegBlood] = useState('O+');
  const [regEmergency, setRegEmergency] = useState('');
  const [deskPatId, setDeskPatId] = useState('MHC-1001');
  const [deskDocId, setDeskDocId] = useState('DOC-101');
  const [deskDate, setDeskDate] = useState(new Date().toISOString().slice(0, 10));
  const [deskSlot, setDeskSlot] = useState('02:00 PM');
  const [deskReason, setDeskReason] = useState('Scheduled via Front Desk');
  const [activeReceipt, setActiveReceipt] = useState<Receipt | null>(null);

  // Admin state
  const [staffRole, setStaffRole] = useState<'DOCTOR' | 'RECEPTIONIST'>('DOCTOR');
  const [staffName, setStaffName] = useState('');
  const [staffEmail, setStaffEmail] = useState('');
  const [staffPhone, setStaffPhone] = useState('');
  const [staffDept, setStaffDept] = useState('Psychiatry');
  const [staffSpec, setStaffSpec] = useState('MD Psychiatry');
  const [staffFeeOrShift, setStaffFeeOrShift] = useState('1000');
  const [dirSearch, setDirSearch] = useState('');
  const [dirRoleFilter, setDirRoleFilter] = useState<'ALL' | Role>('ALL');

  const patients = users.filter((u): u is Patient => u.role === 'PATIENT');
  const doctors = users.filter((u): u is Doctor => u.role === 'DOCTOR');

  const notify = (msg: string) => {
    setBannerMsg(msg);
    setTimeout(() => setBannerMsg(''), 4500);
  };

  const openRoleLogin = (role: Role) => {
    setSelectedRole(role);
    setLoginEmail(DEMO_CREDENTIALS[role].email);
    setLoginPassword(DEMO_CREDENTIALS[role].password);
    setLoginError('');
  };

  const handleLogin = (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedRole) return;
    const match = users.find(
      (u) =>
        u.role === selectedRole &&
        u.email.toLowerCase() === loginEmail.trim().toLowerCase() &&
        u.password === loginPassword
    );
    if (!match) {
      setLoginError(`Invalid email or password for the ${DEMO_CREDENTIALS[selectedRole].label} portal.`);
      return;
    }
    setCurrentUser(match);
    setLoginError('');
    if (match.role === 'PATIENT') setActiveTab('BOOK');
    if (match.role === 'DOCTOR') setActiveTab('SCHEDULE');
    if (match.role === 'RECEPTIONIST') setActiveTab('REGISTER');
    if (match.role === 'ADMIN') setActiveTab('ANALYTICS');
  };

  const handleLogout = () => {
    setCurrentUser(null);
    setSelectedRole(null);
    setBannerMsg('');
  };

  // 1. PORTAL LAUNCHER VIEW
  if (!currentUser && !selectedRole) {
    const roleCards: { role: Role; title: string; desc: string; icon: typeof Users }[] = [
      {
        role: 'PATIENT',
        title: 'Patient Portal',
        desc: 'Book psychiatry & therapy appointments, manage visits, view medical history, prescriptions & wellness tips.',
        icon: HeartPulse,
      },
      {
        role: 'DOCTOR',
        title: 'Doctor Portal',
        desc: "Review today's clinical schedule, inspect patient EHR history, assign safety risk levels & issue prescriptions.",
        icon: Stethoscope,
      },
      {
        role: 'RECEPTIONIST',
        title: 'Receptionist Portal',
        desc: 'Register walk-in patients (MHC-XXXX), coordinate appointments, check-in arrivals & print consultation receipts.',
        icon: UserCheck,
      },
      {
        role: 'ADMIN',
        title: 'Admin Portal',
        desc: 'Track hospital KPIs & high-risk follow-ups, manage doctors and receptionists & audit system directories.',
        icon: ShieldCheck,
      },
    ];

    return (
      <div className="max-w-6xl mx-auto p-6 space-y-6">
        <div className="bg-[#007C9D] text-white rounded-2xl p-6 md:p-8 shadow-sm flex flex-col md:flex-row md:items-center md:justify-between gap-4">
          <div>
            <p className="text-xs font-bold tracking-wider uppercase text-[#FDB913]">
              Apollo MindCare  •  Mental Health Care Patient Management System
            </p>
            <h1 className="text-2xl md:text-3xl font-bold mt-1">MHC-PMS Health Portal</h1>
            <p className="text-sm text-cyan-100 mt-1">
              Compassionate, confidential psychiatric &amp; psychological care management.
            </p>
          </div>
          <div className="bg-[#005B74] border border-[#FDB913] rounded-xl px-4 py-3 flex items-center gap-3 shrink-0">
            <PhoneCall className="w-5 h-5 text-[#FDB913]" />
            <div>
              <div className="text-[11px] font-bold uppercase text-[#FDB913]">24/7 Crisis Helpline</div>
              <div className="text-base font-bold">1800-599-0019  |  Ext. 911</div>
            </div>
          </div>
        </div>

        <div>
          <h2 className="text-xl font-bold text-slate-800">Select Your Portal to Sign In</h2>
          <p className="text-sm text-slate-500">
            Interactive mirror of the Java Swing application. Demo credentials are pre-filled on each login screen.
          </p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-5">
          {roleCards.map(({ role, title, desc, icon: Icon }) => (
            <div
              key={role}
              className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm hover:border-[#007C9D] transition flex flex-col justify-between gap-5"
            >
              <div className="space-y-3">
                <div className="flex items-center justify-between gap-2">
                  <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-md bg-[#E6F4F7] text-[#007C9D] text-xs font-bold uppercase">
                    <Icon className="w-3.5 h-3.5" />
                    {DEMO_CREDENTIALS[role].label}
                  </span>
                  <span className="text-xs text-slate-400 font-mono">
                    {DEMO_CREDENTIALS[role].email}
                  </span>
                </div>
                <h3 className="text-xl font-bold text-slate-800">{title}</h3>
                <p className="text-sm text-slate-600 leading-relaxed">{desc}</p>
              </div>
              <div className="flex justify-end">
                <button
                  onClick={() => openRoleLogin(role)}
                  className="px-5 py-2.5 rounded-xl bg-[#FDB913] hover:bg-[#e5a60b] text-slate-900 font-bold text-sm transition cursor-pointer"
                >
                  Open {title} →
                </button>
              </div>
            </div>
          ))}
        </div>

        <div className="bg-amber-50 border border-[#FDB913] rounded-xl px-5 py-3.5 text-sm text-slate-800 flex items-center gap-3">
          <AlertTriangle className="w-5 h-5 text-amber-600 shrink-0" />
          <span>
            <strong>Mental Health Emergency Notice:</strong> For acute psychiatric crises, call our 24/7 Tele-MANAS / Apollo MindCare Helpline at <strong>1800-599-0019</strong> immediately.
          </span>
        </div>
      </div>
    );
  }

  // 2. ROLE-SPECIFIC LOGIN VIEW
  if (!currentUser && selectedRole) {
    const meta = DEMO_CREDENTIALS[selectedRole];
    return (
      <div className="max-w-lg mx-auto p-6 mt-6">
        <div className="bg-white rounded-2xl border border-slate-200 overflow-hidden shadow-sm">
          <div className="bg-[#007C9D] px-6 py-4 flex items-center justify-between text-white">
            <span className="font-bold text-sm tracking-wide uppercase">
              Apollo MindCare • {meta.label} Portal
            </span>
            <button
              onClick={() => setSelectedRole(null)}
              className="px-3 py-1.5 rounded-lg bg-white text-[#007C9D] text-xs font-bold hover:bg-cyan-50 cursor-pointer"
            >
              ← All Portals
            </button>
          </div>
          <form onSubmit={handleLogin} className="p-6 space-y-4">
            <div>
              <h2 className="text-xl font-bold text-slate-800">Sign in as {meta.label}</h2>
              <p className="text-xs text-slate-500 mt-1">
                Enter your Apollo MindCare credentials to access your workspace.
              </p>
            </div>

            {loginError && (
              <div className="bg-red-50 border border-red-200 text-red-700 text-xs font-medium px-3 py-2.5 rounded-lg">
                {loginError}
              </div>
            )}

            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">Email Address</label>
              <input
                type="email"
                value={loginEmail}
                onChange={(e) => setLoginEmail(e.target.value)}
                className="w-full px-3.5 py-2.5 rounded-lg border border-slate-300 text-sm focus:outline-none focus:border-[#007C9D]"
                required
              />
            </div>

            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">Password</label>
              <input
                type="password"
                value={loginPassword}
                onChange={(e) => setLoginPassword(e.target.value)}
                className="w-full px-3.5 py-2.5 rounded-lg border border-slate-300 text-sm focus:outline-none focus:border-[#007C9D]"
                required
              />
            </div>

            <div className="bg-[#E6F4F7] border border-[#007C9D]/30 rounded-xl p-3 text-xs space-y-1">
              <div className="font-bold text-[#005B74]">Pre-filled Demo Credentials ({meta.label})</div>
              <div className="text-slate-700 font-mono">
                Email: {meta.email} | Password: {meta.password}
              </div>
            </div>

            <button
              type="submit"
              className="w-full py-3 rounded-xl bg-[#FDB913] hover:bg-[#e5a60b] text-slate-900 font-bold text-sm transition cursor-pointer"
            >
              Sign In to {meta.label} Dashboard
            </button>
          </form>
        </div>
      </div>
    );
  }

  // 3. AUTHENTICATED ROLE DASHBOARDS
  const navItems: Record<Role, { id: string; label: string; icon: typeof CalendarCheck }[]> = {
    PATIENT: [
      { id: 'BOOK', label: 'Book Appointment', icon: CalendarCheck },
      { id: 'APPOINTMENTS', label: 'My Appointments', icon: ClipboardList },
      { id: 'HISTORY', label: 'Medical History & Rx', icon: FileText },
      { id: 'PROFILE', label: 'Self-Assessment & Profile', icon: HeartPulse },
    ],
    DOCTOR: [
      { id: 'SCHEDULE', label: "Today's Schedule", icon: ClipboardList },
      { id: 'EHR', label: 'Consultation & EHR', icon: Stethoscope },
      { id: 'AVAILABILITY', label: 'Availability & Slots', icon: CheckCircle2 },
    ],
    RECEPTIONIST: [
      { id: 'REGISTER', label: 'Patient Registration', icon: UserPlus },
      { id: 'APPOINTMENT_DESK', label: 'Appointment Desk', icon: CalendarCheck },
      { id: 'CHECKIN_BILLING', label: 'Check-In & Billing', icon: CreditCard },
    ],
    ADMIN: [
      { id: 'ANALYTICS', label: 'System Analytics', icon: Activity },
      { id: 'STAFF', label: 'Staff Management', icon: Users },
      { id: 'DIRECTORY', label: 'Audit & Directory', icon: Search },
    ],
  };

  const user = currentUser!;
  const today = new Date().toISOString().slice(0, 10);

  return (
    <div className="max-w-7xl mx-auto p-4 md:p-6">
      <div className="bg-white rounded-2xl border border-slate-200 overflow-hidden shadow-sm flex flex-col lg:flex-row min-h-[680px]">
        {/* Apollo Teal Sidebar */}
        <aside className="lg:w-64 bg-[#007C9D] text-white p-5 flex flex-col justify-between shrink-0">
          <div className="space-y-5">
            <div>
              <div className="text-lg font-bold tracking-tight">APOLLO MINDCARE</div>
              <div className="text-xs font-semibold text-[#FDB913]">
                MHC-PMS • {DEMO_CREDENTIALS[user.role].label} Portal
              </div>
            </div>

            <div className="bg-[#005B74] rounded-xl p-3.5 space-y-0.5">
              <div className="font-bold text-sm">{user.name}</div>
              <div className="text-xs text-cyan-100 font-mono">ID: {user.userId}</div>
            </div>

            <nav className="space-y-1.5">
              {navItems[user.role].map((item) => {
                const Icon = item.icon;
                const active = activeTab === item.id;
                return (
                  <button
                    key={item.id}
                    onClick={() => setActiveTab(item.id)}
                    className={`w-full flex items-center gap-2.5 px-3.5 py-2.5 rounded-xl text-sm font-bold transition cursor-pointer ${
                      active
                        ? 'bg-[#FDB913] text-slate-900'
                        : 'bg-[#005B74] text-white hover:bg-[#004c61]'
                    }`}
                  >
                    <Icon className="w-4 h-4 shrink-0" />
                    {item.label}
                  </button>
                );
              })}
            </nav>
          </div>

          <button
            onClick={handleLogout}
            className="mt-6 w-full flex items-center justify-center gap-2 py-2.5 rounded-xl bg-[#FDB913] hover:bg-[#e5a60b] text-slate-900 font-bold text-sm transition cursor-pointer"
          >
            <LogOut className="w-4 h-4" />
            Logout to Portal
          </button>
        </aside>

        {/* Right Main Content */}
        <main className="flex-1 bg-[#F4F7F9] flex flex-col">
          <header className="bg-white border-b border-slate-200 px-6 py-4 flex flex-wrap items-center justify-between gap-2">
            <h2 className="text-lg font-bold text-slate-800">
              {navItems[user.role].find((i) => i.id === activeTab)?.label}
            </h2>
            <div className="text-xs text-slate-500">
              Clinical Date: <span className="font-semibold text-slate-700">{today}</span> | 24/7 Crisis Line: 1800-599-0019
            </div>
          </header>

          {bannerMsg && (
            <div className="mx-6 mt-4 bg-emerald-50 border border-emerald-300 text-emerald-800 px-4 py-2.5 rounded-xl text-sm font-medium flex items-center gap-2">
              <CheckCircle2 className="w-4 h-4 text-emerald-600 shrink-0" />
              {bannerMsg}
            </div>
          )}

          <div className="p-6 flex-1 overflow-y-auto space-y-6">
            {/* ================= PATIENT PORTAL ================= */}
            {user.role === 'PATIENT' && activeTab === 'BOOK' && (() => {
              const pat = user as Patient;
              const deptDoctors = doctors.filter((d) => d.department === bookDept);
              const selectedDoc = doctors.find((d) => d.userId === bookDocId) ?? deptDoctors[0];

              const confirmBooking = (e: React.FormEvent) => {
                e.preventDefault();
                if (!selectedDoc || !selectedDoc.available) {
                  notify('Please choose an available specialist.');
                  return;
                }
                const newApt: Appointment = {
                  appointmentId: `APT-${5006 + appointments.length}`,
                  patientId: pat.userId,
                  patientName: pat.name,
                  doctorId: selectedDoc.userId,
                  doctorName: selectedDoc.name,
                  department: selectedDoc.department,
                  date: bookDate,
                  timeSlot: bookSlot,
                  status: 'Scheduled',
                  reason: bookReason.trim() || 'Mental wellness consultation',
                  fee: selectedDoc.consultationFee,
                };
                setAppointments((prev) => [newApt, ...prev]);
                notify(`Appointment ${newApt.appointmentId} confirmed with ${selectedDoc.name} on ${bookDate} (${bookSlot}).`);
                setActiveTab('APPOINTMENTS');
              };

              return (
                <div className="space-y-5">
                  <div className="bg-white rounded-2xl border border-slate-200 p-4 flex flex-wrap items-center gap-4">
                    <label className="text-sm font-bold text-slate-700">Mental Health Specialty:</label>
                    <select
                      value={bookDept}
                      onChange={(e) => {
                        const dept = e.target.value;
                        setBookDept(dept);
                        const first = doctors.find((d) => d.department === dept && d.available);
                        if (first) {
                          setBookDocId(first.userId);
                          setBookSlot(first.availableSlots[0] ?? '10:30 AM');
                        }
                      }}
                      className="px-3.5 py-2 rounded-lg border border-slate-300 text-sm bg-white"
                    >
                      {departments.map((d) => (
                        <option key={d.departmentId} value={d.name}>
                          {d.name}
                        </option>
                      ))}
                    </select>
                    <span className="text-xs text-slate-500">
                      {departments.find((d) => d.name === bookDept)?.description}
                    </span>
                  </div>

                  <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
                    <div className="bg-white rounded-2xl border border-slate-200 p-5 space-y-3">
                      <h3 className="font-bold text-slate-800">Available Specialists</h3>
                      {deptDoctors.map((doc) => {
                        const isSelected = selectedDoc?.userId === doc.userId;
                        return (
                          <div
                            key={doc.userId}
                            className={`rounded-xl border p-4 flex items-center justify-between gap-3 ${
                              isSelected ? 'border-[#007C9D] bg-[#E6F4F7]/50' : 'border-slate-200 bg-[#F4F7F9]'
                            }`}
                          >
                            <div>
                              <div className="font-bold text-slate-800">{doc.name}</div>
                              <div className="text-xs text-slate-500">{doc.specialization}</div>
                              <div className="text-xs font-bold mt-1.5 flex items-center gap-2">
                                <span className="text-slate-700">Fee: ₹{doc.consultationFee}</span>
                                <span className={doc.available ? 'text-emerald-700' : 'text-red-600'}>
                                  • {doc.available ? 'Available' : 'Unavailable'}
                                </span>
                              </div>
                            </div>
                            <button
                              disabled={!doc.available}
                              onClick={() => {
                                setBookDocId(doc.userId);
                                setBookSlot(doc.availableSlots[0] ?? '10:30 AM');
                              }}
                              className={`px-4 py-2 rounded-lg text-xs font-bold cursor-pointer ${
                                doc.available
                                  ? 'bg-[#007C9D] text-white hover:bg-[#005B74]'
                                  : 'bg-slate-200 text-slate-400 cursor-not-allowed'
                              }`}
                            >
                              {isSelected ? 'Selected' : 'Select'}
                            </button>
                          </div>
                        );
                      })}
                    </div>

                    <form onSubmit={confirmBooking} className="bg-white rounded-2xl border border-slate-200 p-5 space-y-4">
                      <h3 className="font-bold text-slate-800">Confirm Consultation Slot</h3>
                      <div className="text-sm font-bold text-[#007C9D]">
                        {selectedDoc ? `${selectedDoc.name} • ₹${selectedDoc.consultationFee}` : 'No doctor selected'}
                      </div>
                      <div>
                        <label className="block text-xs font-bold text-slate-700 mb-1">Preferred Date</label>
                        <input
                          type="date"
                          value={bookDate}
                          min={today}
                          onChange={(e) => setBookDate(e.target.value)}
                          className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm"
                          required
                        />
                      </div>
                      <div>
                        <label className="block text-xs font-bold text-slate-700 mb-1">Available Time Slot</label>
                        <select
                          value={bookSlot}
                          onChange={(e) => setBookSlot(e.target.value)}
                          className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm bg-white"
                        >
                          {(selectedDoc?.availableSlots ?? ['10:30 AM']).map((slot) => (
                            <option key={slot} value={slot}>
                              {slot}
                            </option>
                          ))}
                        </select>
                      </div>
                      <div>
                        <label className="block text-xs font-bold text-slate-700 mb-1">Consultation Reason</label>
                        <input
                          type="text"
                          value={bookReason}
                          onChange={(e) => setBookReason(e.target.value)}
                          className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm"
                          required
                        />
                      </div>
                      <button
                        type="submit"
                        className="w-full py-2.5 rounded-xl bg-[#FDB913] hover:bg-[#e5a60b] text-slate-900 font-bold text-sm cursor-pointer"
                      >
                        Confirm Appointment Booking
                      </button>
                    </form>
                  </div>
                </div>
              );
            })()}

            {user.role === 'PATIENT' && activeTab === 'APPOINTMENTS' && (() => {
              const myApts = appointments.filter((a) => a.patientId === user.userId);
              return (
                <div className="bg-white rounded-2xl border border-slate-200 p-5 space-y-4">
                  <h3 className="font-bold text-slate-800">My Upcoming &amp; Past Consultations</h3>
                  <div className="overflow-x-auto">
                    <table className="w-full text-sm text-left border-collapse">
                      <thead>
                        <tr className="bg-[#007C9D] text-white text-xs uppercase">
                          <th className="py-2.5 px-3">ID</th>
                          <th className="py-2.5 px-3">Doctor</th>
                          <th className="py-2.5 px-3">Department</th>
                          <th className="py-2.5 px-3">Date &amp; Slot</th>
                          <th className="py-2.5 px-3">Status</th>
                          <th className="py-2.5 px-3">Fee</th>
                          <th className="py-2.5 px-3">Action</th>
                        </tr>
                      </thead>
                      <tbody>
                        {myApts.map((a, idx) => (
                          <tr key={a.appointmentId} className={idx % 2 === 0 ? 'bg-white' : 'bg-[#F4F7F9]'}>
                            <td className="py-2.5 px-3 font-mono text-xs">{a.appointmentId}</td>
                            <td className="py-2.5 px-3 font-semibold">{a.doctorName}</td>
                            <td className="py-2.5 px-3">{a.department}</td>
                            <td className="py-2.5 px-3">{a.date} • {a.timeSlot}</td>
                            <td className="py-2.5 px-3 font-semibold">{a.status}</td>
                            <td className="py-2.5 px-3">₹{a.fee}</td>
                            <td className="py-2.5 px-3">
                              {(a.status === 'Scheduled' || a.status === 'Checked-In') && (
                                <button
                                  onClick={() => {
                                    setAppointments((prev) =>
                                      prev.map((item) =>
                                        item.appointmentId === a.appointmentId
                                          ? { ...item, status: 'Cancelled' }
                                          : item
                                      )
                                    );
                                    notify(`Appointment ${a.appointmentId} cancelled.`);
                                  }}
                                  className="px-2.5 py-1 rounded bg-red-600 text-white text-xs font-bold hover:bg-red-700 cursor-pointer"
                                >
                                  Cancel
                                </button>
                              )}
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              );
            })()}

            {user.role === 'PATIENT' && activeTab === 'HISTORY' && (() => {
              const myRecords = records.filter((r) => r.patientId === user.userId);
              const activeRec = myRecords.find((r) => r.recordId === selectedRecordId) ?? myRecords[0];
              return (
                <div className="space-y-5">
                  <div className="bg-white rounded-2xl border border-slate-200 p-5 space-y-3">
                    <h3 className="font-bold text-slate-800">Read-Only Electronic Health Records (EHR)</h3>
                    <div className="overflow-x-auto">
                      <table className="w-full text-sm text-left">
                        <thead>
                          <tr className="bg-[#007C9D] text-white text-xs uppercase">
                            <th className="py-2.5 px-3">Record ID</th>
                            <th className="py-2.5 px-3">Date</th>
                            <th className="py-2.5 px-3">Clinician</th>
                            <th className="py-2.5 px-3">Diagnosis</th>
                            <th className="py-2.5 px-3">Score</th>
                            <th className="py-2.5 px-3">Risk</th>
                          </tr>
                        </thead>
                        <tbody>
                          {myRecords.map((r, i) => (
                            <tr
                              key={r.recordId}
                              onClick={() => setSelectedRecordId(r.recordId)}
                              className={`cursor-pointer ${
                                activeRec?.recordId === r.recordId
                                  ? 'bg-[#E6F4F7]'
                                  : i % 2 === 0
                                  ? 'bg-white'
                                  : 'bg-[#F4F7F9]'
                              }`}
                            >
                              <td className="py-2.5 px-3 font-mono text-xs">{r.recordId}</td>
                              <td className="py-2.5 px-3">{r.date}</td>
                              <td className="py-2.5 px-3">{r.doctorName}</td>
                              <td className="py-2.5 px-3 font-semibold">{r.diagnosis}</td>
                              <td className="py-2.5 px-3">{r.assessmentScore} / 27</td>
                              <td className="py-2.5 px-3 font-bold">{r.riskLevel}</td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  </div>
                  {activeRec && (
                    <div className="bg-white rounded-2xl border border-slate-200 p-5 space-y-2 text-sm">
                      <div className="font-bold text-[#007C9D]">
                        Clinical Summary &amp; Prescribed Medications ({activeRec.recordId})
                      </div>
                      <div><strong>Clinician:</strong> {activeRec.doctorName} ({activeRec.date})</div>
                      <div><strong>Clinical Observations:</strong> {activeRec.clinicalNotes}</div>
                      <div className="bg-[#F4F7F9] p-3 rounded-xl border border-slate-200">
                        <strong>Digital Prescription / Care Plan:</strong> {activeRec.prescription}
                      </div>
                    </div>
                  )}
                </div>
              );
            })()}

            {user.role === 'PATIENT' && activeTab === 'PROFILE' && (() => {
              const pat = user as Patient;
              return (
                <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
                  <div className="bg-white rounded-2xl border border-slate-200 p-5 space-y-3">
                    <h3 className="font-bold text-slate-800">Personal Details &amp; Emergency Contact</h3>
                    <div className="text-xs text-slate-500">Patient ID: {pat.userId} • DOB: {pat.dateOfBirth}</div>
                    <div>
                      <label className="block text-xs font-bold text-slate-700 mb-1">Phone</label>
                      <input
                        defaultValue={pat.phone}
                        onBlur={(e) => {
                          const val = e.target.value.trim();
                          if (val) {
                            setUsers((prev) =>
                              prev.map((u) => (u.userId === pat.userId ? { ...u, phone: val } : u))
                            );
                            setCurrentUser({ ...pat, phone: val });
                          }
                        }}
                        className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm"
                      />
                    </div>
                    <div>
                      <label className="block text-xs font-bold text-slate-700 mb-1">Emergency Contact</label>
                      <input
                        defaultValue={pat.emergencyContact}
                        onBlur={(e) => {
                          const val = e.target.value.trim();
                          if (val) {
                            setUsers((prev) =>
                              prev.map((u) =>
                                u.userId === pat.userId ? { ...u, emergencyContact: val } : u
                              )
                            );
                            setCurrentUser({ ...pat, emergencyContact: val });
                          }
                        }}
                        className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm"
                      />
                    </div>
                    <button
                      onClick={() => notify('Patient profile details updated.')}
                      className="px-4 py-2 rounded-xl bg-[#FDB913] text-slate-900 font-bold text-sm cursor-pointer"
                    >
                      Save Profile Updates
                    </button>
                  </div>

                  <div className="bg-white rounded-2xl border border-slate-200 p-5 space-y-4">
                    <h3 className="font-bold text-[#007C9D]">Daily Mental Wellness Check-In</h3>
                    <div>
                      <label className="block text-xs font-bold text-slate-700 mb-1">
                        Today&apos;s Stress Level: {stressLevel} / 5
                      </label>
                      <input
                        type="range"
                        min={1}
                        max={5}
                        value={stressLevel}
                        onChange={(e) => setStressLevel(Number(e.target.value))}
                        className="w-full accent-[#007C9D]"
                      />
                    </div>
                    <div>
                      <label className="block text-xs font-bold text-slate-700 mb-1">Sleep Quality</label>
                      <select
                        value={sleepHours}
                        onChange={(e) => setSleepHours(e.target.value)}
                        className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm bg-white"
                      >
                        <option>Less than 5 hours</option>
                        <option>5 - 6 hours</option>
                        <option>7 - 8 hours (Optimal)</option>
                        <option>More than 8 hours</option>
                      </select>
                    </div>
                    <button
                      onClick={() =>
                        notify(
                          stressLevel >= 4
                            ? `Elevated stress (${stressLevel}/5) noted. Consider scheduling a Counseling follow-up or calling 1800-599-0019.`
                            : `Steady wellness check-in (${stressLevel}/5, ${sleepHours}). Keep up your daily mindfulness routine!`
                        )
                      }
                      className="px-4 py-2 rounded-xl bg-[#007C9D] text-white font-bold text-sm cursor-pointer"
                    >
                      Evaluate Wellness Guidance
                    </button>
                  </div>
                </div>
              );
            })()}

            {/* ================= DOCTOR PORTAL ================= */}
            {user.role === 'DOCTOR' && activeTab === 'SCHEDULE' && (() => {
              const doc = user as Doctor;
              const docApts = appointments.filter(
                (a) => a.doctorId === doc.userId && (!todayOnly || a.date === today)
              );
              return (
                <div className="bg-white rounded-2xl border border-slate-200 p-5 space-y-4">
                  <div className="flex flex-wrap items-center justify-between gap-3">
                    <h3 className="font-bold text-slate-800">
                      Assigned Schedule — {doc.department}
                    </h3>
                    <label className="flex items-center gap-2 text-sm text-slate-700">
                      <input
                        type="checkbox"
                        checked={todayOnly}
                        onChange={(e) => setTodayOnly(e.target.checked)}
                        className="accent-[#007C9D]"
                      />
                      Today Only ({today})
                    </label>
                  </div>
                  <div className="overflow-x-auto">
                    <table className="w-full text-sm text-left">
                      <thead>
                        <tr className="bg-[#007C9D] text-white text-xs uppercase">
                          <th className="py-2.5 px-3">Apt ID</th>
                          <th className="py-2.5 px-3">Patient</th>
                          <th className="py-2.5 px-3">Date &amp; Slot</th>
                          <th className="py-2.5 px-3">Status</th>
                          <th className="py-2.5 px-3">Reason</th>
                          <th className="py-2.5 px-3">Action</th>
                        </tr>
                      </thead>
                      <tbody>
                        {docApts.map((a, i) => (
                          <tr key={a.appointmentId} className={i % 2 === 0 ? 'bg-white' : 'bg-[#F4F7F9]'}>
                            <td className="py-2.5 px-3 font-mono text-xs">{a.appointmentId}</td>
                            <td className="py-2.5 px-3 font-semibold">{a.patientName} ({a.patientId})</td>
                            <td className="py-2.5 px-3">{a.date} • {a.timeSlot}</td>
                            <td className="py-2.5 px-3 font-semibold">{a.status}</td>
                            <td className="py-2.5 px-3 text-slate-600">{a.reason}</td>
                            <td className="py-2.5 px-3">
                              <button
                                onClick={() => {
                                  setConsultPatientId(a.patientId);
                                  setConsultAptId(a.appointmentId);
                                  setActiveTab('EHR');
                                }}
                                className="px-3 py-1 rounded bg-[#FDB913] text-slate-900 text-xs font-bold cursor-pointer"
                              >
                                Open EHR
                              </button>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              );
            })()}

            {user.role === 'DOCTOR' && activeTab === 'EHR' && (() => {
              const doc = user as Doctor;
              const patRecords = records.filter((r) => r.patientId === consultPatientId);

              const saveConsult = (e: React.FormEvent) => {
                e.preventDefault();
                const scoreNum = Number(assessmentScore);
                if (Number.isNaN(scoreNum) || scoreNum < 0 || scoreNum > 27) {
                  notify('Assessment score must be between 0 and 27.');
                  return;
                }
                const newRec: MedicalRecord = {
                  recordId: `EHR-${7005 + records.length}`,
                  patientId: consultPatientId,
                  doctorId: doc.userId,
                  doctorName: doc.name,
                  date: today,
                  diagnosis: diagnosis.trim(),
                  clinicalNotes: clinicalNotes.trim(),
                  assessmentScore: scoreNum,
                  riskLevel,
                  prescription: prescription.trim(),
                };
                setRecords((prev) => [newRec, ...prev]);
                if (consultAptId) {
                  setAppointments((prev) =>
                    prev.map((a) =>
                      a.appointmentId === consultAptId ? { ...a, status: 'Completed' } : a
                    )
                  );
                }
                setDiagnosis('');
                setClinicalNotes('');
                setPrescription('');
                notify(
                  `EHR ${newRec.recordId} saved (${riskLevel} Risk).` +
                    (riskLevel === 'High' ? ' Priority 72-hour safety follow-up triggered!' : '')
                );
              };

              return (
                <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
                  <div className="bg-white rounded-2xl border border-slate-200 p-5 space-y-4">
                    <div>
                      <label className="block text-xs font-bold text-slate-700 mb-1">Select Patient</label>
                      <select
                        value={consultPatientId}
                        onChange={(e) => setConsultPatientId(e.target.value)}
                        className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm bg-white"
                      >
                        {patients.map((p) => (
                          <option key={p.userId} value={p.userId}>
                            {p.name} ({p.userId})
                          </option>
                        ))}
                      </select>
                    </div>
                    <h4 className="font-bold text-sm text-slate-800">Prior Mental Health History</h4>
                    <div className="space-y-2.5 max-h-96 overflow-y-auto">
                      {patRecords.map((r) => (
                        <div key={r.recordId} className="p-3 rounded-xl border border-slate-200 bg-[#F4F7F9] text-xs space-y-1">
                          <div className="flex justify-between font-bold">
                            <span>{r.diagnosis}</span>
                            <span
                              className={
                                r.riskLevel === 'High'
                                  ? 'text-red-600'
                                  : r.riskLevel === 'Moderate'
                                  ? 'text-amber-600'
                                  : 'text-emerald-700'
                              }
                            >
                              {r.riskLevel} Risk ({r.assessmentScore}/27)
                            </span>
                          </div>
                          <div className="text-slate-500">{r.date} • {r.doctorName}</div>
                          <div>{r.clinicalNotes}</div>
                          <div className="font-semibold text-[#007C9D]">Rx: {r.prescription}</div>
                        </div>
                      ))}
                    </div>
                  </div>

                  <form onSubmit={saveConsult} className="bg-white rounded-2xl border border-slate-200 p-5 space-y-3">
                    <h3 className="font-bold text-[#007C9D]">New Clinical Evaluation &amp; Digital Prescription</h3>
                    <div>
                      <label className="block text-xs font-bold text-slate-700 mb-1">Primary Diagnosis</label>
                      <input
                        value={diagnosis}
                        onChange={(e) => setDiagnosis(e.target.value)}
                        placeholder="e.g., Generalized Anxiety Disorder (F41.1)"
                        className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm"
                        required
                      />
                    </div>
                    <div className="grid grid-cols-2 gap-3">
                      <div>
                        <label className="block text-xs font-bold text-slate-700 mb-1">PHQ-9 / GAD-7 (0-27)</label>
                        <input
                          type="number"
                          min={0}
                          max={27}
                          value={assessmentScore}
                          onChange={(e) => setAssessmentScore(e.target.value)}
                          className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm"
                          required
                        />
                      </div>
                      <div>
                        <label className="block text-xs font-bold text-slate-700 mb-1">Safety Risk Level</label>
                        <select
                          value={riskLevel}
                          onChange={(e) => setRiskLevel(e.target.value as RiskLevel)}
                          className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm bg-white"
                        >
                          <option value="Low">Low</option>
                          <option value="Moderate">Moderate</option>
                          <option value="High">High</option>
                        </select>
                      </div>
                    </div>
                    <div>
                      <label className="block text-xs font-bold text-slate-700 mb-1">Clinical Observations</label>
                      <textarea
                        rows={3}
                        value={clinicalNotes}
                        onChange={(e) => setClinicalNotes(e.target.value)}
                        className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm"
                        required
                      />
                    </div>
                    <div>
                      <label className="block text-xs font-bold text-slate-700 mb-1">Digital Prescription</label>
                      <textarea
                        rows={2}
                        value={prescription}
                        onChange={(e) => setPrescription(e.target.value)}
                        className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm"
                        required
                      />
                    </div>
                    <button
                      type="submit"
                      className="w-full py-2.5 rounded-xl bg-[#FDB913] hover:bg-[#e5a60b] text-slate-900 font-bold text-sm cursor-pointer"
                    >
                      Save Clinical Record &amp; Issue Prescription
                    </button>
                  </form>
                </div>
              );
            })()}

            {user.role === 'DOCTOR' && activeTab === 'AVAILABILITY' && (() => {
              const doc = user as Doctor;
              const toggleAvail = () => {
                const updated = !doc.available;
                setUsers((prev) =>
                  prev.map((u) => (u.userId === doc.userId ? { ...u, available: updated } : u))
                );
                setCurrentUser({ ...doc, available: updated });
                notify(`Consultation status set to ${updated ? 'Available' : 'Unavailable'}.`);
              };
              return (
                <div className="bg-white rounded-2xl border border-slate-200 p-6 space-y-4">
                  <h3 className="font-bold text-slate-800">Clinician Availability Toggle</h3>
                  <p className="text-sm text-slate-600">
                    Current Status:{' '}
                    <strong className={doc.available ? 'text-emerald-700' : 'text-red-600'}>
                      {doc.available ? 'AVAILABLE FOR BOOKINGS' : 'UNAVAILABLE (PAUSED)'}
                    </strong>
                  </p>
                  <button
                    onClick={toggleAvail}
                    className={`px-5 py-2.5 rounded-xl text-white font-bold text-sm cursor-pointer ${
                      doc.available ? 'bg-red-600 hover:bg-red-700' : 'bg-emerald-600 hover:bg-emerald-700'
                    }`}
                  >
                    {doc.available ? 'Pause New Bookings' : 'Enable Bookings'}
                  </button>
                </div>
              );
            })()}

            {/* ================= RECEPTIONIST PORTAL ================= */}
            {user.role === 'RECEPTIONIST' && activeTab === 'REGISTER' && (() => {
              const handleRegister = (e: React.FormEvent) => {
                e.preventDefault();
                const newId = `MHC-${1005 + patients.length}`;
                const newPat: Patient = {
                  userId: newId,
                  name: regName.trim(),
                  email: regEmail.trim().toLowerCase(),
                  password: 'pat123',
                  role: 'PATIENT',
                  phone: regPhone.trim(),
                  dateOfBirth: regDob,
                  bloodGroup: regBlood.trim() || 'O+',
                  emergencyContact: regEmergency.trim(),
                  wellnessGoal: 'Initial mental health registration.',
                  permissions: ['BOOK_APPOINTMENT', 'VIEW_OWN_APPOINTMENTS'],
                };
                setUsers((prev) => [...prev, newPat]);
                setRegName('');
                setRegEmail('');
                setRegPhone('');
                setRegEmergency('');
                notify(`Registered ${newPat.name} with Patient ID ${newId} (default password: pat123).`);
              };

              return (
                <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
                  <form onSubmit={handleRegister} className="bg-white rounded-2xl border border-slate-200 p-5 space-y-3">
                    <h3 className="font-bold text-[#007C9D]">Register Walk-In / New Patient</h3>
                    <input
                      placeholder="Full Name *"
                      value={regName}
                      onChange={(e) => setRegName(e.target.value)}
                      className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm"
                      required
                    />
                    <input
                      type="email"
                      placeholder="Email Address *"
                      value={regEmail}
                      onChange={(e) => setRegEmail(e.target.value)}
                      className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm"
                      required
                    />
                    <input
                      placeholder="Phone Number *"
                      value={regPhone}
                      onChange={(e) => setRegPhone(e.target.value)}
                      className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm"
                      required
                    />
                    <div className="grid grid-cols-2 gap-3">
                      <input
                        type="date"
                        value={regDob}
                        onChange={(e) => setRegDob(e.target.value)}
                        className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm"
                        required
                      />
                      <input
                        placeholder="Blood Group"
                        value={regBlood}
                        onChange={(e) => setRegBlood(e.target.value)}
                        className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm"
                      />
                    </div>
                    <input
                      placeholder="Emergency Contact (Name & Phone) *"
                      value={regEmergency}
                      onChange={(e) => setRegEmergency(e.target.value)}
                      className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm"
                      required
                    />
                    <button
                      type="submit"
                      className="w-full py-2.5 rounded-xl bg-[#FDB913] text-slate-900 font-bold text-sm cursor-pointer"
                    >
                      Register Patient &amp; Generate MHC ID
                    </button>
                  </form>

                  <div className="bg-white rounded-2xl border border-slate-200 p-5 space-y-3">
                    <h3 className="font-bold text-slate-800">Registered Patients ({patients.length})</h3>
                    <table className="w-full text-xs text-left">
                      <thead>
                        <tr className="bg-[#007C9D] text-white uppercase">
                          <th className="py-2 px-2.5">MHC ID</th>
                          <th className="py-2 px-2.5">Name</th>
                          <th className="py-2 px-2.5">Phone</th>
                          <th className="py-2 px-2.5">Blood</th>
                        </tr>
                      </thead>
                      <tbody>
                        {patients.map((p, i) => (
                          <tr key={p.userId} className={i % 2 === 0 ? 'bg-white' : 'bg-[#F4F7F9]'}>
                            <td className="py-2 px-2.5 font-mono font-bold text-[#007C9D]">{p.userId}</td>
                            <td className="py-2 px-2.5 font-semibold">{p.name}</td>
                            <td className="py-2 px-2.5">{p.phone}</td>
                            <td className="py-2 px-2.5">{p.bloodGroup}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              );
            })()}

            {user.role === 'RECEPTIONIST' && activeTab === 'APPOINTMENT_DESK' && (() => {
              const scheduleDesk = (e: React.FormEvent) => {
                e.preventDefault();
                const pat = patients.find((p) => p.userId === deskPatId);
                const doc = doctors.find((d) => d.userId === deskDocId);
                if (!pat || !doc) return;
                const newApt: Appointment = {
                  appointmentId: `APT-${5006 + appointments.length}`,
                  patientId: pat.userId,
                  patientName: pat.name,
                  doctorId: doc.userId,
                  doctorName: doc.name,
                  department: doc.department,
                  date: deskDate,
                  timeSlot: deskSlot,
                  status: 'Scheduled',
                  reason: deskReason,
                  fee: doc.consultationFee,
                };
                setAppointments((prev) => [newApt, ...prev]);
                notify(`Scheduled ${newApt.appointmentId} for ${pat.name} with ${doc.name}.`);
              };

              return (
                <div className="space-y-5">
                  <form onSubmit={scheduleDesk} className="bg-white rounded-2xl border border-slate-200 p-4 grid grid-cols-1 md:grid-cols-5 gap-3 items-end">
                    <div>
                      <label className="block text-xs font-bold text-slate-700 mb-1">Patient</label>
                      <select value={deskPatId} onChange={(e) => setDeskPatId(e.target.value)} className="w-full px-2.5 py-2 rounded-lg border border-slate-300 text-xs bg-white">
                        {patients.map((p) => <option key={p.userId} value={p.userId}>{p.name}</option>)}
                      </select>
                    </div>
                    <div>
                      <label className="block text-xs font-bold text-slate-700 mb-1">Doctor</label>
                      <select value={deskDocId} onChange={(e) => setDeskDocId(e.target.value)} className="w-full px-2.5 py-2 rounded-lg border border-slate-300 text-xs bg-white">
                        {doctors.map((d) => <option key={d.userId} value={d.userId}>{d.name}</option>)}
                      </select>
                    </div>
                    <div>
                      <label className="block text-xs font-bold text-slate-700 mb-1">Date</label>
                      <input type="date" value={deskDate} onChange={(e) => setDeskDate(e.target.value)} className="w-full px-2.5 py-2 rounded-lg border border-slate-300 text-xs" />
                    </div>
                    <div>
                      <label className="block text-xs font-bold text-slate-700 mb-1">Slot</label>
                      <select value={deskSlot} onChange={(e) => setDeskSlot(e.target.value)} className="w-full px-2.5 py-2 rounded-lg border border-slate-300 text-xs bg-white">
                        {['09:30 AM', '10:30 AM', '11:30 AM', '02:00 PM', '03:30 PM', '05:00 PM'].map((s) => (
                          <option key={s} value={s}>{s}</option>
                        ))}
                      </select>
                    </div>
                    <button type="submit" className="py-2 px-4 rounded-lg bg-[#FDB913] text-slate-900 font-bold text-xs cursor-pointer">
                      Schedule
                    </button>
                  </form>

                  <div className="bg-white rounded-2xl border border-slate-200 p-5 overflow-x-auto">
                    <table className="w-full text-xs text-left">
                      <thead>
                        <tr className="bg-[#007C9D] text-white uppercase">
                          <th className="py-2.5 px-3">Apt ID</th>
                          <th className="py-2.5 px-3">Patient</th>
                          <th className="py-2.5 px-3">Doctor</th>
                          <th className="py-2.5 px-3">Date &amp; Slot</th>
                          <th className="py-2.5 px-3">Status</th>
                          <th className="py-2.5 px-3">Actions</th>
                        </tr>
                      </thead>
                      <tbody>
                        {appointments.map((a, i) => (
                          <tr key={a.appointmentId} className={i % 2 === 0 ? 'bg-white' : 'bg-[#F4F7F9]'}>
                            <td className="py-2.5 px-3 font-mono">{a.appointmentId}</td>
                            <td className="py-2.5 px-3 font-semibold">{a.patientName}</td>
                            <td className="py-2.5 px-3">{a.doctorName}</td>
                            <td className="py-2.5 px-3">{a.date} • {a.timeSlot}</td>
                            <td className="py-2.5 px-3 font-semibold">{a.status}</td>
                            <td className="py-2.5 px-3 flex gap-2">
                              {a.status === 'Scheduled' && (
                                <button
                                  onClick={() => {
                                    setAppointments((prev) =>
                                      prev.map((x) =>
                                        x.appointmentId === a.appointmentId ? { ...x, status: 'Cancelled' } : x
                                      )
                                    );
                                  }}
                                  className="px-2.5 py-1 rounded bg-red-600 text-white font-bold cursor-pointer"
                                >
                                  Cancel
                                </button>
                              )}
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              );
            })()}

            {user.role === 'RECEPTIONIST' && activeTab === 'CHECKIN_BILLING' && (() => {
              const recUser = user as Receptionist;
              return (
                <div className="space-y-5">
                  <div className="bg-white rounded-2xl border border-slate-200 p-5 space-y-3 overflow-x-auto">
                    <h3 className="font-bold text-slate-800">Arrival Check-In &amp; Consultation Billing</h3>
                    <table className="w-full text-xs text-left">
                      <thead>
                        <tr className="bg-[#007C9D] text-white uppercase">
                          <th className="py-2.5 px-3">Apt ID</th>
                          <th className="py-2.5 px-3">Patient</th>
                          <th className="py-2.5 px-3">Doctor</th>
                          <th className="py-2.5 px-3">Status</th>
                          <th className="py-2.5 px-3">Fee</th>
                          <th className="py-2.5 px-3">Queue Actions</th>
                        </tr>
                      </thead>
                      <tbody>
                        {appointments.filter((a) => a.status !== 'Cancelled').map((a, i) => (
                          <tr key={a.appointmentId} className={i % 2 === 0 ? 'bg-white' : 'bg-[#F4F7F9]'}>
                            <td className="py-2.5 px-3 font-mono">{a.appointmentId}</td>
                            <td className="py-2.5 px-3 font-semibold">{a.patientName}</td>
                            <td className="py-2.5 px-3">{a.doctorName}</td>
                            <td className="py-2.5 px-3 font-semibold">{a.status}</td>
                            <td className="py-2.5 px-3">₹{a.fee}</td>
                            <td className="py-2.5 px-3 flex gap-2">
                              {a.status === 'Scheduled' && (
                                <button
                                  onClick={() => {
                                    setAppointments((prev) =>
                                      prev.map((x) =>
                                        x.appointmentId === a.appointmentId ? { ...x, status: 'Checked-In' } : x
                                      )
                                    );
                                    notify(`${a.patientName} marked Checked-In.`);
                                  }}
                                  className="px-2.5 py-1 rounded bg-[#007C9D] text-white font-bold cursor-pointer"
                                >
                                  Check-In
                                </button>
                              )}
                              <button
                                onClick={() => {
                                  const rcp: Receipt = {
                                    receiptId: `RCP-${9002 + receipts.length}`,
                                    appointmentId: a.appointmentId,
                                    patientId: a.patientId,
                                    patientName: a.patientName,
                                    doctorName: a.doctorName,
                                    amount: a.fee,
                                    issuedAt: new Date().toISOString().slice(0, 16).replace('T', ' '),
                                    issuedBy: recUser.name,
                                  };
                                  setReceipts((prev) => [rcp, ...prev]);
                                  setActiveReceipt(rcp);
                                  notify(`Receipt ${rcp.receiptId} generated (₹${rcp.amount}).`);
                                }}
                                className="px-2.5 py-1 rounded bg-[#FDB913] text-slate-900 font-bold cursor-pointer"
                              >
                                Generate Receipt
                              </button>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>

                  {activeReceipt && (
                    <div className="bg-slate-900 text-slate-100 rounded-2xl p-5 font-mono text-xs space-y-1">
                      <div className="text-[#FDB913] font-bold">APOLLO MINDCARE — CONSULTATION FEE RECEIPT</div>
                      <div>Receipt No: {activeReceipt.receiptId} | Issued At: {activeReceipt.issuedAt}</div>
                      <div>Patient: {activeReceipt.patientName} ({activeReceipt.patientId}) | Apt: {activeReceipt.appointmentId}</div>
                      <div>Clinician: {activeReceipt.doctorName} | Amount Paid: INR {activeReceipt.amount.toFixed(2)}</div>
                      <div>Issued By: {activeReceipt.issuedBy} ({recUser.deskNumber})</div>
                    </div>
                  )}
                </div>
              );
            })()}

            {/* ================= ADMIN PORTAL ================= */}
            {user.role === 'ADMIN' && activeTab === 'ANALYTICS' && (() => {
              const highRiskCount = records.filter((r) => r.riskLevel === 'High').length;
              const todayAptsCount = appointments.filter((a) => a.date === today && a.status !== 'Cancelled').length;
              const activeDocCount = doctors.filter((d) => d.available).length;
              return (
                <div className="space-y-6">
                  <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
                    {[
                      { label: 'Total Patients', val: patients.length, color: 'text-[#007C9D]', bar: 'bg-[#007C9D]' },
                      { label: 'Active Doctors', val: `${activeDocCount} / ${doctors.length}`, color: 'text-emerald-700', bar: 'bg-emerald-600' },
                      { label: "Today's Appointments", val: todayAptsCount, color: 'text-amber-600', bar: 'bg-[#FDB913]' },
                      { label: 'High-Risk Follow-Ups', val: highRiskCount, color: 'text-red-600', bar: 'bg-red-600' },
                    ].map((kpi) => (
                      <div key={kpi.label} className="bg-white rounded-2xl border border-slate-200 overflow-hidden shadow-sm">
                        <div className={`h-1.5 ${kpi.bar}`} />
                        <div className="p-4">
                          <div className="text-xs font-bold uppercase text-slate-500">{kpi.label}</div>
                          <div className={`text-3xl font-bold mt-2 ${kpi.color}`}>{kpi.val}</div>
                        </div>
                      </div>
                    ))}
                  </div>

                  <div className="bg-white rounded-2xl border border-slate-200 p-5 space-y-3">
                    <h3 className="font-bold text-slate-800">Clinical Risk Monitoring &amp; EHR Assessments</h3>
                    <table className="w-full text-xs text-left">
                      <thead>
                        <tr className="bg-[#007C9D] text-white uppercase">
                          <th className="py-2.5 px-3">Record</th>
                          <th className="py-2.5 px-3">Patient ID</th>
                          <th className="py-2.5 px-3">Clinician</th>
                          <th className="py-2.5 px-3">Diagnosis</th>
                          <th className="py-2.5 px-3">Score</th>
                          <th className="py-2.5 px-3">Risk Level</th>
                        </tr>
                      </thead>
                      <tbody>
                        {records.map((r, i) => (
                          <tr key={r.recordId} className={i % 2 === 0 ? 'bg-white' : 'bg-[#F4F7F9]'}>
                            <td className="py-2.5 px-3 font-mono">{r.recordId}</td>
                            <td className="py-2.5 px-3">{r.patientId}</td>
                            <td className="py-2.5 px-3">{r.doctorName}</td>
                            <td className="py-2.5 px-3 font-semibold">{r.diagnosis}</td>
                            <td className="py-2.5 px-3">{r.assessmentScore}/27</td>
                            <td className={`py-2.5 px-3 font-bold ${r.riskLevel === 'High' ? 'text-red-600' : 'text-slate-700'}`}>
                              {r.riskLevel}
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              );
            })()}

            {user.role === 'ADMIN' && activeTab === 'STAFF' && (() => {
              const staffList = users.filter((u) => u.role === 'DOCTOR' || u.role === 'RECEPTIONIST');
              const addStaff = (e: React.FormEvent) => {
                e.preventDefault();
                if (staffRole === 'DOCTOR') {
                  const newDoc: Doctor = {
                    userId: `DOC-${200 + staffList.length}`,
                    name: staffName.trim(),
                    email: staffEmail.trim().toLowerCase(),
                    password: 'doc123',
                    role: 'DOCTOR',
                    phone: staffPhone.trim(),
                    department: staffDept,
                    specialization: staffSpec.trim() || 'Psychiatry Specialist',
                    consultationFee: Number(staffFeeOrShift) || 1000,
                    available: true,
                    availableSlots: ['09:30 AM', '11:30 AM', '03:30 PM'],
                    permissions: ['VIEW_ASSIGNED_SCHEDULE', 'CREATE_MEDICAL_RECORD'],
                  };
                  setUsers((prev) => [...prev, newDoc]);
                } else {
                  const newRec: Receptionist = {
                    userId: `REC-${200 + staffList.length}`,
                    name: staffName.trim(),
                    email: staffEmail.trim().toLowerCase(),
                    password: 'rec123',
                    role: 'RECEPTIONIST',
                    phone: staffPhone.trim(),
                    deskNumber: staffSpec.trim() || 'Desk-C',
                    shift: staffFeeOrShift.trim() || 'Morning',
                    permissions: ['REGISTER_PATIENT', 'CHECK_IN_PATIENT'],
                  };
                  setUsers((prev) => [...prev, newRec]);
                }
                setStaffName('');
                setStaffEmail('');
                setStaffPhone('');
                notify(`${staffRole} added to staff directory.`);
              };

              return (
                <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
                  <form onSubmit={addStaff} className="bg-white rounded-2xl border border-slate-200 p-5 space-y-3">
                    <h3 className="font-bold text-[#007C9D]">Add Clinical / Front-Desk Staff</h3>
                    <select value={staffRole} onChange={(e) => setStaffRole(e.target.value as 'DOCTOR' | 'RECEPTIONIST')} className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm bg-white">
                      <option value="DOCTOR">Doctor</option>
                      <option value="RECEPTIONIST">Receptionist</option>
                    </select>
                    <input placeholder="Full Name *" value={staffName} onChange={(e) => setStaffName(e.target.value)} className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm" required />
                    <input type="email" placeholder="Email *" value={staffEmail} onChange={(e) => setStaffEmail(e.target.value)} className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm" required />
                    <input placeholder="Phone *" value={staffPhone} onChange={(e) => setStaffPhone(e.target.value)} className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm" required />
                    {staffRole === 'DOCTOR' && (
                      <select value={staffDept} onChange={(e) => setStaffDept(e.target.value)} className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm bg-white">
                        {departments.map((d) => <option key={d.departmentId} value={d.name}>{d.name}</option>)}
                      </select>
                    )}
                    <input placeholder={staffRole === 'DOCTOR' ? 'Specialization' : 'Desk Number'} value={staffSpec} onChange={(e) => setStaffSpec(e.target.value)} className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm" />
                    <input placeholder={staffRole === 'DOCTOR' ? 'Consultation Fee (₹)' : 'Shift'} value={staffFeeOrShift} onChange={(e) => setStaffFeeOrShift(e.target.value)} className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm" />
                    <button type="submit" className="w-full py-2.5 rounded-xl bg-[#FDB913] text-slate-900 font-bold text-sm cursor-pointer">
                      Add Staff Member
                    </button>
                  </form>

                  <div className="bg-white rounded-2xl border border-slate-200 p-5 space-y-3 overflow-x-auto">
                    <h3 className="font-bold text-slate-800">Doctors &amp; Receptionists</h3>
                    <table className="w-full text-xs text-left">
                      <thead>
                        <tr className="bg-[#007C9D] text-white uppercase">
                          <th className="py-2 px-2.5">ID</th>
                          <th className="py-2 px-2.5">Name</th>
                          <th className="py-2 px-2.5">Role</th>
                          <th className="py-2 px-2.5">Dept / Desk</th>
                          <th className="py-2 px-2.5">Action</th>
                        </tr>
                      </thead>
                      <tbody>
                        {staffList.map((s, i) => (
                          <tr key={s.userId} className={i % 2 === 0 ? 'bg-white' : 'bg-[#F4F7F9]'}>
                            <td className="py-2 px-2.5 font-mono">{s.userId}</td>
                            <td className="py-2 px-2.5 font-semibold">{s.name}</td>
                            <td className="py-2 px-2.5">{s.role}</td>
                            <td className="py-2 px-2.5">
                              {s.role === 'DOCTOR' ? `${(s as Doctor).department} (₹${(s as Doctor).consultationFee})` : (s as Receptionist).deskNumber}
                            </td>
                            <td className="py-2 px-2.5">
                              <button
                                onClick={() => {
                                  setUsers((prev) => prev.filter((x) => x.userId !== s.userId));
                                  notify(`Removed ${s.name}.`);
                                }}
                                className="px-2 py-1 rounded bg-red-600 text-white font-bold cursor-pointer"
                              >
                                Remove
                              </button>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              );
            })()}

            {user.role === 'ADMIN' && activeTab === 'DIRECTORY' && (() => {
              const q = dirSearch.trim().toLowerCase();
              const filtered = users.filter((u) => {
                if (dirRoleFilter !== 'ALL' && u.role !== dirRoleFilter) return false;
                if (!q) return true;
                return (
                  u.name.toLowerCase().includes(q) ||
                  u.userId.toLowerCase().includes(q) ||
                  u.email.toLowerCase().includes(q)
                );
              });

              return (
                <div className="bg-white rounded-2xl border border-slate-200 p-5 space-y-4">
                  <div className="flex flex-wrap items-center gap-3">
                    <input
                      placeholder="Search name, ID, or email..."
                      value={dirSearch}
                      onChange={(e) => setDirSearch(e.target.value)}
                      className="px-3.5 py-2 rounded-lg border border-slate-300 text-sm flex-1 min-w-[220px]"
                    />
                    <select
                      value={dirRoleFilter}
                      onChange={(e) => setDirRoleFilter(e.target.value as 'ALL' | Role)}
                      className="px-3 py-2 rounded-lg border border-slate-300 text-sm bg-white"
                    >
                      <option value="ALL">All Roles</option>
                      <option value="PATIENT">Patient</option>
                      <option value="DOCTOR">Doctor</option>
                      <option value="RECEPTIONIST">Receptionist</option>
                      <option value="ADMIN">Admin</option>
                    </select>
                  </div>
                  <div className="overflow-x-auto">
                    <table className="w-full text-xs text-left">
                      <thead>
                        <tr className="bg-[#007C9D] text-white uppercase">
                          <th className="py-2.5 px-3">User ID</th>
                          <th className="py-2.5 px-3">Full Name</th>
                          <th className="py-2.5 px-3">Role</th>
                          <th className="py-2.5 px-3">Email</th>
                          <th className="py-2.5 px-3">Phone</th>
                        </tr>
                      </thead>
                      <tbody>
                        {filtered.map((u, i) => (
                          <tr key={u.userId} className={i % 2 === 0 ? 'bg-white' : 'bg-[#F4F7F9]'}>
                            <td className="py-2.5 px-3 font-mono font-bold text-[#007C9D]">{u.userId}</td>
                            <td className="py-2.5 px-3 font-semibold">{u.name}</td>
                            <td className="py-2.5 px-3">{u.role}</td>
                            <td className="py-2.5 px-3">{u.email}</td>
                            <td className="py-2.5 px-3">{u.phone}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              );
            })()}
          </div>
        </main>
      </div>
    </div>
  );
}
