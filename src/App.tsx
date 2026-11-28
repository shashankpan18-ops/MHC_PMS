import { useState } from 'react';
import { Code2, MonitorPlay } from 'lucide-react';
import {
  INITIAL_APPOINTMENTS,
  INITIAL_DEPARTMENTS,
  INITIAL_RECEIPTS,
  INITIAL_RECORDS,
  INITIAL_USERS,
} from './data/seedData';
import { AnyUser, Appointment, MedicalRecord, Receipt } from './types/mhcpms';
import { PortalSimulator } from './components/PortalSimulator';
import { JavaSourceViewer } from './components/JavaSourceViewer';

export default function App() {
  const [viewMode, setViewMode] = useState<'PORTAL' | 'JAVA_CODE'>('PORTAL');
  const [users, setUsers] = useState<AnyUser[]>(INITIAL_USERS);
  const [appointments, setAppointments] = useState<Appointment[]>(INITIAL_APPOINTMENTS);
  const [records, setRecords] = useState<MedicalRecord[]>(INITIAL_RECORDS);
  const [receipts, setReceipts] = useState<Receipt[]>(INITIAL_RECEIPTS);

  return (
    <div className="min-h-screen bg-[#F4F7F9] text-[#1E293B]">
      {/* Top Switcher Bar */}
      <div className="bg-white border-b border-slate-200 px-6 py-3 flex flex-wrap items-center justify-between gap-3 sticky top-0 z-20">
        <div className="flex items-center gap-2.5">
          <div className="w-3 h-3 rounded-full bg-[#007C9D]" />
          <span className="font-bold text-sm text-slate-800">
            Apollo MindCare — MHC-PMS (Java 17 Swing + Interactive Portal Preview)
          </span>
        </div>

        <div className="inline-flex bg-[#F4F7F9] p-1 rounded-xl border border-slate-200">
          <button
            onClick={() => setViewMode('PORTAL')}
            className={`inline-flex items-center gap-2 px-4 py-1.5 rounded-lg text-xs font-bold transition cursor-pointer ${
              viewMode === 'PORTAL'
                ? 'bg-[#007C9D] text-white'
                : 'text-slate-600 hover:text-slate-900'
            }`}
          >
            <MonitorPlay className="w-3.5 h-3.5" />
            Interactive Portal Preview
          </button>
          <button
            onClick={() => setViewMode('JAVA_CODE')}
            className={`inline-flex items-center gap-2 px-4 py-1.5 rounded-lg text-xs font-bold transition cursor-pointer ${
              viewMode === 'JAVA_CODE'
                ? 'bg-[#007C9D] text-white'
                : 'text-slate-600 hover:text-slate-900'
            }`}
          >
            <Code2 className="w-3.5 h-3.5" />
            Java 17 Swing Source Code
          </button>
        </div>
      </div>

      {viewMode === 'PORTAL' ? (
        <PortalSimulator
          users={users}
          setUsers={setUsers}
          departments={INITIAL_DEPARTMENTS}
          appointments={appointments}
          setAppointments={setAppointments}
          records={records}
          setRecords={setRecords}
          receipts={receipts}
          setReceipts={setReceipts}
        />
      ) : (
        <JavaSourceViewer />
      )}
    </div>
  );
}
