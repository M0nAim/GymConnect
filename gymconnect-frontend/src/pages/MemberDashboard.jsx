import { useEffect, useState } from 'react';
import { memberProfileAPI, memberProgramsAPI, memberSessionsAPI } from '../services/api';

export default function MemberDashboard() {
  const [profile, setProfile] = useState(null);
  const [programs, setPrograms] = useState([]);
  const [sessions, setSessions] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      const [profileRes, programsRes, sessionsRes] = await Promise.all([
        memberProfileAPI.get(),
        memberProgramsAPI.getAll(),
        memberSessionsAPI.getAll(),
      ]);
      setProfile(profileRes.data);
      setPrograms(programsRes.data);
      setSessions(sessionsRes.data);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-gray-100">
      <header className="bg-primary text-white p-4">
        <h1 className="text-xl font-bold">GymConnect</h1>
      </header>
      
      <div className="p-4">
        <div className="bg-white p-4 rounded-lg shadow mb-4">
          <h2 className="text-lg font-semibold">Welcome, {profile?.name}</h2>
          <p className="text-gray-500">{profile?.email}</p>
        </div>

        <h3 className="text-lg font-semibold mb-3">My Programs</h3>
        <div className="space-y-3 mb-4">
          {programs.map(program => (
            <div key={program.id} className="bg-white p-4 rounded-lg shadow">
              <h4 className="font-semibold">{program.name}</h4>
              <p className="text-sm text-gray-500">{program.description}</p>
              <p className="text-sm text-gray-500 mt-2">{program.exercises?.length || 0} exercises</p>
            </div>
          ))}
        </div>

        <h3 className="text-lg font-semibold mb-3">My Sessions</h3>
        <div className="bg-white rounded-lg shadow overflow-hidden">
          <table className="min-w-full">
            <thead className="bg-gray-50">
              <tr>
                <th className="px-4 py-2 text-left">Date</th>
                <th className="px-4 py-2 text-left">Duration</th>
                <th className="px-4 py-2 text-left">Notes</th>
              </tr>
            </thead>
            <tbody className="divide-y">
              {sessions.map(session => (
                <tr key={session.id}>
                  <td className="px-4 py-2">{session.date}</td>
                  <td className="px-4 py-2">{session.durationMinutes} min</td>
                  <td className="px-4 py-2">{session.notes}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}