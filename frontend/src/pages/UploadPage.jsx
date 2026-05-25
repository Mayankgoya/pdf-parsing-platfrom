import { useState, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import MainLayout from '../components/MainLayout';
import api from '../services/api';

export default function UploadPage() {
  const [file, setFile] = useState(null);
  const [isDragging, setIsDragging] = useState(false);
  const [loading, setLoading] = useState(false);
  const [success, setSuccess] = useState(false);
  const [error, setError] = useState(null);
  const [response, setResponse] = useState(null);
  const fileInputRef = useRef(null);
  const navigate = useNavigate();

  const handleDragOver = (e) => {
    e.preventDefault();
    setIsDragging(true);
  };

  const handleDragLeave = () => {
    setIsDragging(false);
  };

  const handleDrop = (e) => {
    e.preventDefault();
    setIsDragging(false);
    const droppedFile = e.dataTransfer.files[0];
    if (droppedFile && droppedFile.type === 'application/pdf') {
      setFile(droppedFile);
      setError(null);
    } else {
      setError('Please select a valid PDF file.');
    }
  };

  const handleFileSelect = (e) => {
    const selectedFile = e.target.files[0];
    if (selectedFile && selectedFile.type === 'application/pdf') {
      setFile(selectedFile);
      setError(null);
    } else {
      setError('Please select a valid PDF file.');
    }
  };

  const handleUpload = async () => {
    if (!file) {
      setError('No file selected.');
      return;
    }

    setLoading(true);
    setError(null);
    setSuccess(false);

    try {
      const formData = new FormData();
      formData.append('file', file);
      const res = await api.post('/files/upload', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      });
      setSuccess(true);
      setResponse(res.data);
      setFile(null);
      if (fileInputRef.current) {
        fileInputRef.current.value = '';
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Upload failed. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  const handleDownload = () => {
    if (response) {
      navigate('/history');
    }
  };

  return (
    <MainLayout>
      <div className="p-8">
        <h1 className="text-4xl font-bold text-slate-900 mb-8">Upload PDF</h1>

        {error && <div className="mb-6 p-4 bg-rose-100 border border-rose-200 text-rose-700 rounded-lg">{error}</div>}

        {success && response && (
          <div className="mb-6 p-4 bg-emerald-100 border border-emerald-200 text-emerald-700 rounded-lg">
            <p className="font-semibold">✓ File processed successfully!</p>
            <p className="text-sm mt-2">Excel file: {response.generatedExcelName}</p>
            <button
              onClick={handleDownload}
              className="text-sm font-semibold text-emerald-700 hover:underline mt-3 inline-block"
            >
              View in History →
            </button>
          </div>
        )}

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
          <div
            onDragOver={handleDragOver}
            onDragLeave={handleDragLeave}
            onDrop={handleDrop}
            className={`p-12 rounded-2xl border-2 border-dashed text-center transition-colors cursor-pointer ${
              isDragging ? 'border-sky-500 bg-sky-50' : 'border-slate-300 bg-slate-50 hover:border-slate-400'
            }`}
          >
            <div className="text-5xl mb-4">📄</div>
            <h3 className="text-lg font-semibold text-slate-900 mb-2">Drag and drop your PDF</h3>
            <p className="text-slate-600 text-sm mb-6">or click to browse</p>
            <input
              ref={fileInputRef}
              type="file"
              accept=".pdf"
              onChange={handleFileSelect}
              className="hidden"
              id="file-input"
            />
            <label htmlFor="file-input" className="px-6 py-3 bg-slate-900 text-white rounded-lg font-medium hover:bg-slate-800 cursor-pointer inline-block">
              Select File
            </label>
            {file && <p className="mt-4 text-sm text-slate-600">Selected: {file.name}</p>}
          </div>

          <div className="bg-white rounded-2xl shadow p-8">
            <h3 className="text-lg font-semibold text-slate-900 mb-6">Upload Details</h3>
            <div className="space-y-4 mb-6">
              <div>
                <p className="text-sm text-slate-600 font-medium mb-2">File</p>
                <p className="text-slate-900">{file ? file.name : 'No file selected'}</p>
              </div>
              <div>
                <p className="text-sm text-slate-600 font-medium mb-2">Size</p>
                <p className="text-slate-900">{file ? (file.size / 1024 / 1024).toFixed(2) + ' MB' : '—'}</p>
              </div>
            </div>

            <button
              onClick={handleUpload}
              disabled={!file || loading}
              className="w-full py-3 rounded-lg bg-sky-600 text-white font-semibold hover:bg-sky-700 disabled:opacity-50 disabled:cursor-not-allowed transition-colors flex items-center justify-center space-x-2"
            >
              {loading ? (
                <>
                  <div className="w-4 h-4 border-2 border-white border-t-transparent rounded-full animate-spin"></div>
                  <span>Processing...</span>
                </>
              ) : (
                <span>Upload & Process</span>
              )}
            </button>
          </div>
        </div>
      </div>
    </MainLayout>
  );
}

