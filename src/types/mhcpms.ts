export type Role = 'PATIENT' | 'DOCTOR' | 'RECEPTIONIST' | 'ADMIN';
export type AppointmentStatus = 'Scheduled' | 'Checked-In' | 'Completed' | 'Cancelled';
export type RiskLevel = 'Low' | 'Moderate' | 'High';

export interface User {
  userId: string;
  name: string;
  email: string;
  password: string;
  role: Role;
  phone: string;
  permissions: string[];
}

export interface Patient extends User {
  role: 'PATIENT';
  dateOfBirth: string;
  bloodGroup: string;
  emergencyContact: string;
  wellnessGoal: string;
}

export interface Doctor extends User {
  role: 'DOCTOR';
  department: string;
  specialization: string;
  consultationFee: number;
  available: boolean;
  availableSlots: string[];
}

export interface Receptionist extends User {
  role: 'RECEPTIONIST';
  deskNumber: string;
  shift: string;
}

export interface Admin extends User {
  role: 'ADMIN';
  adminLevel: string;
}

export type AnyUser = Patient | Doctor | Receptionist | Admin;

export interface Department {
  departmentId: string;
  name: string;
  description: string;
  headDoctor: string;
}

export interface Appointment {
  appointmentId: string;
  patientId: string;
  patientName: string;
  doctorId: string;
  doctorName: string;
  department: string;
  date: string;
  timeSlot: string;
  status: AppointmentStatus;
  reason: string;
  fee: number;
}

export interface MedicalRecord {
  recordId: string;
  patientId: string;
  doctorId: string;
  doctorName: string;
  date: string;
  diagnosis: string;
  clinicalNotes: string;
  assessmentScore: number;
  riskLevel: RiskLevel;
  prescription: string;
}

export interface Receipt {
  receiptId: string;
  appointmentId: string;
  patientId: string;
  patientName: string;
  doctorName: string;
  amount: number;
  issuedAt: string;
  issuedBy: string;
}
