import { useEffect, useState } from 'react';
import api from '../services/api';
import MainLayout from '../components/MainLayout';

export default function HistoryPage() {
  const [files, setFiles] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [deleting, setDeleting] = useState(null);

  useEffect(() => {
    fetchHistory();
  }, []);

  const fetchHistory = async () => {
    try {
      const res = await api.get('/files/history');
      setFiles(res.data || []);
    } catch (err) {
      setError('Failed to load file history.');
    } finally {
      setLoading(false);
    }
  };

  const handleDownload = async (fileId, excelName) => {
    try {
      const res = await api.get(`/files/download/${fileId}`, { responseType: 'blob' });
      const url = window.URL.createObjectURL(new Blob([res.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', excelName || 'download.xlsx');
      document.body.appendChild(link);
      link.click();
      link.parentNode.removeChild(link);
      window.URL.revokeObjectURL(url);
    } catch (err) {
      setError('Failed to download file. Please try again.');
    }
  };

  const handleDelete = async (fileId) => {
    if (!confirm('Are you sure you want to delete this file?')) return;

    setDeleting(fileId);
    try {
      await api.delete(`/files/${fileId}`);
      setFiles(files.filter((f) => f.id !== fileId));
    } catch (err) {
      setError('Failed to delete file.');
    } finally {
      setDeleting(null);
    }
  };

  if (loading) {
    return (
      <MainLayout>
        <div className="flex items-center justify-center h-full">
          <div className="text-slate-600">Loading history...</div>
        </div>
      </MainLayout>
    );
  }

  return (
    <MainLayout>
      <div className="p-8">
        <h1 className="text-4xl font-bold text-slate-900 mb-8">Upload History</h1>

        {error && <div className="mb-6 p-4 bg-rose-100 border border-rose-200 text-rose-700 rounded-lg">{error}</div>}

        <div className="bg-white rounded-2xl shadow overflow-hidden">
          {files.length === 0 ? (
            <div className="p-8 text-center">
              <p className="text-slate-600">No files uploaded yet.</p>
            </div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead>
                  <tr className="bg-slate-50 border-b border-slate-200">
                    <th className="px-6 py-4 text-left text-sm font-semibold text-slate-900">Original File</th>
                    <th className="px-6 py-4 text-left text-sm font-semibold text-slate-900">Generated Excel</th>
                    <th className="px-6 py-4 text-left text-sm font-semibold text-slate-900">Status</th>
                    <th className="px-6 py-4 text-left text-sm font-semibold text-slate-900">Upload Date</th>
                    <th className="px-6 py-4 text-left text-sm font-semibold text-slate-900">Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {files.map((file) => (
                    <tr key={file.id} className="border-b border-slate-200 hover:bg-slate-50 transition-colors">
                      <td className="px-6 py-4 text-sm text-slate-900 truncate max-w-xs">{file.originalFileName}</td>
                      <td className="px-6 py-4 text-sm text-slate-600 truncate max-w-xs">{file.generatedExcelName || '—'}</td>
                      <td className="px-6 py-4 text-sm">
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
                      </td>
                      <td className="px-6 py-4 text-sm text-slate-600">{new Date(file.createdAt).toLocaleDateString()}</td>
                      <td className="px-6 py-4 text-sm space-x-2 flex items-center">
                        {file.uploadStatus === 'PROCESSED' && file.generatedExcelName && (
                          <button
                            onClick={() => handleDownload(file.id, file.generatedExcelName)}
                            className="px-3 py-2 rounded-lg bg-sky-100 text-sky-700 hover:bg-sky-200 font-medium text-xs transition-colors"
                          >
                            Download
                          </button>
                        )}
                        <button
                          onClick={() => handleDelete(file.id)}
                          disabled={deleting === file.id}
                          className="px-3 py-2 rounded-lg bg-rose-100 text-rose-700 hover:bg-rose-200 font-medium text-xs transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
                        >
                          {deleting === file.id ? 'Deleting...' : 'Delete'}
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </MainLayout>
  );
}
