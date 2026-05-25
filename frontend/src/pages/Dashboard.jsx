import { useEffect, useState } from 'react';
import api from '../services/api';
import MainLayout from '../components/MainLayout';

export default function Dashboard() {
  const [stats, setStats] = useState({ totalFiles: 0, processedFiles: 0, processingHistory: [] });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchStats = async () => {
      try {
        const filesRes = await api.get('/files/history');
        // Defensively ensure we have an array to prevent runtime errors
        const files = Array.isArray(filesRes.data) ? filesRes.data : [];

        // Correctly calculate the total number of processed files
        const processedCount = files.filter((f) => f && f.uploadStatus === 'PROCESSED').length;

        setStats({
          totalFiles: files.length,
          processedFiles: processedCount,
          processingHistory: files.slice(0, 5),
        });
      } catch (err) {
        // Log the full error to the console to help debug the "blank screen" issue
        console.error("Error fetching dashboard stats:", err);
        setError('Failed to load dashboard stats. See browser console for more details.');
      } finally {
        setLoading(false);
      }
    };

    fetchStats();
  }, []);

  if (loading) {
    return (
      <MainLayout>
        <div className="flex items-center justify-center h-full">
          <div className="text-slate-600">Loading dashboard...</div>
        </div>
      </MainLayout>
    );
  }

  return (
    <MainLayout>
      <div className="p-8">
        <h1 className="text-4xl font-bold text-slate-900 mb-8">Dashboard</h1>

        {error && <div className="mb-6 p-4 bg-rose-100 border border-rose-200 text-rose-700 rounded-lg">{error}</div>}

        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
          <div className="bg-white rounded-2xl shadow p-6 border-l-4 border-sky-500">
            <p className="text-slate-600 text-sm font-medium mb-2">Total Files Uploaded</p>
            <p className="text-4xl font-bold text-slate-900">{stats.totalFiles}</p>
          </div>
          <div className="bg-white rounded-2xl shadow p-6 border-l-4 border-emerald-500">
            <p className="text-slate-600 text-sm font-medium mb-2">Processed Successfully</p>
            <p className="text-4xl font-bold text-slate-900">{stats.processedFiles}</p>
          </div>
          <div className="bg-white rounded-2xl shadow p-6 border-l-4 border-amber-500">
            <p className="text-slate-600 text-sm font-medium mb-2">Recent Uploads</p>
            <p className="text-4xl font-bold text-slate-900">{Math.min(stats.totalFiles, 5)}</p>
          </div>
        </div>

        <div className="bg-white rounded-2xl shadow p-6">
          <h2 className="text-xl font-semibold text-slate-900 mb-4">Recent Activity</h2>
          {stats.processingHistory.length === 0 ? (
            <p className="text-slate-500 text-sm">No recent uploads. Start by uploading your first PDF.</p>
          ) : (
            <div className="space-y-3">
              {stats.processingHistory.map((file) => (
                <div key={file.id} className="flex items-center justify-between p-4 bg-slate-50 rounded-lg border border-slate-200">
                  <div>
                    <p className="font-medium text-slate-900 truncate">{file.originalFileName}</p>
                    <p className="text-xs text-slate-500">{new Date(file.createdAt).toLocaleDateString()}</p>
                  </div>
                  <span
                    className={`px-3 py-1 rounded-full text-xs font-semibold ${
                      file.uploadStatus === 'PROCESSED'
                        ? 'bg-emerald-100 text-emerald-700'
                        : file.uploadStatus === 'FAILED'
                        ? 'bg-rose-100 text-rose-700'
                        : 'bg-amber-100 text-amber-700'
                    }`}
                  >
                    {file.uploadStatus}
                  </span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </MainLayout>
  );
}
