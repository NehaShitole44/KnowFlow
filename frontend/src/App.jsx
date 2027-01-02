
import { useEffect, useState } from 'react'
import Auth from './Auth';
const API_BASE_URL = import.meta.env.VITE_API_URL || "https://knowflow-ymqe.onrender.com";

function App() {
  const [user, setUser] = useState(null);
  const [checkingSession, setCheckingSession] = useState(true);

useEffect(() => {
  const checkSession = async () => {
    try {
      const response = await fetch(
       `${API_BASE_URL}/api/auth/me`,
        {
          credentials: 'include',
        }
      );

      if (response.ok) {
        const data = await response.json();
        setUser(data);
      }
    } catch (error) {
      console.error('Session check failed:', error);
    } finally {
      setCheckingSession(false);
    }
  };

  checkSession();
}, []);
  
const handleLogout = async () => {
  try {
    await fetch(`${API_BASE_URL}/api/auth/logout`, {
      method: 'POST',
      credentials: 'include',
    });
  } catch (error) {
    console.error('Logout failed:', error);
  } finally {
    setUser(null);
    setDocuments([]);
    setChatHistory([]);
  }
};

  const [documents, setDocuments] = useState([])
  const [searchTerm, setSearchTerm] = useState('')
  const [sortOrder, setSortOrder] = useState('newest')
  const [selectedDocument, setSelectedDocument] = useState(null)
const [documentLoading, setDocumentLoading] = useState(false)
  const [chatHistory, setChatHistory] = useState([])
const [historyLoading, setHistoryLoading] = useState(false)
  const [loading, setLoading] = useState(true)
  const [darkMode, setDarkMode] = useState(true)
  const [question, setQuestion] = useState('')
const [chatAnswer, setChatAnswer] = useState(null)
const [chatLoading, setChatLoading] = useState(false)
const [chatError, setChatError] = useState('')
  const [uploading, setUploading] = useState(false)
  const [uploadProgress, setUploadProgress] = useState(0)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const totalStorage = documents.reduce(
  (total, doc) => total + (doc.fileSize || 0),
  0
)

const totalStorageMB = (totalStorage / (1024 * 1024)).toFixed(2)

const averageFileSize = documents.length > 0
  ? (totalStorage / documents.length / (1024 * 1024)).toFixed(2)
  : '0.00'

  const fetchDocuments = async () => {
  setDocuments([]);

  try {
    const response = await fetch(`${API_BASE_URL}/api/documents`, {
      credentials: 'include'
    });

    if (!response.ok) {
      throw new Error('Unable to load documents');
    }

    const data = await response.json();
    setDocuments(data);
    setError('');
  } catch (error) {
    setDocuments([]);
    setError('Unable to connect to the backend.');
    console.error('Fetch documents failed:', error);
  } finally {
    setLoading(false);
  }
};
useEffect(() => {
  let cancelled = false;

  const loadUserData = async () => {
    if (!user?.id) {
      setDocuments([]);
      setChatHistory([]);
      setSelectedDocument(null);
      setLoading(false);
      return;
    }

    setDocuments([]);
    setChatHistory([]);
    setSelectedDocument(null);
    setLoading(true);

    try {
      const [docsResponse, historyResponse] = await Promise.all([
        fetch(`${API_BASE_URL}/api/documents`, {
          credentials: 'include'
        }),
        fetch(`${API_BASE_URL}/api/chat/history`, {
          credentials: 'include'
        })
      ]);

      if (!docsResponse.ok || !historyResponse.ok) {
        throw new Error('Unable to load account data');
      }

      const [docs, history] = await Promise.all([
        docsResponse.json(),
        historyResponse.json()
      ]);

      if (!cancelled) {
        setDocuments(docs);
        setChatHistory(history);
      }
    } catch (error) {
      if (!cancelled) {
        setDocuments([]);
        setChatHistory([]);
        console.error(error);
      }
    } finally {
      if (!cancelled) {
        setLoading(false);
      }
    }
  };

  loadUserData();

  return () => {
    cancelled = true;
  };
}, [user?.id]);

  
const handleUpload = async (event) => {
  const file = event.target.files[0]
  if (!file) return

  if (file.type !== 'application/pdf') {
    setError('Please select a PDF file.')
    event.target.value = ''
    return
  }

  const formData = new FormData()
  formData.append('file', file)

  setUploading(true)
  setUploadProgress(0)
  setMessage('')
  setError('')

  try {
    await new Promise((resolve, reject) => {
      const xhr = new XMLHttpRequest()

      xhr.open('POST', `${API_BASE_URL}/api/documents/upload`)
xhr.withCredentials = true

      xhr.upload.onprogress = (event) => {
        if (event.lengthComputable) {
          const percent = Math.round(
            (event.loaded / event.total) * 100
          )
          setUploadProgress(percent)
        }
      }

      xhr.onload = () => {
        if (xhr.status >= 200 && xhr.status < 300) {
          resolve()
        } else {
          reject(new Error('PDF upload failed.'))
        }
      }

      xhr.onerror = () => {
        reject(new Error('Unable to connect to the backend.'))
      }

      xhr.send(formData)
    })

    setUploadProgress(100)
    setMessage('PDF uploaded successfully!')
    await fetchDocuments()

  } catch (err) {
    setError(err.message)
  } finally {
    setUploading(false)
    event.target.value = ''
  }
}



const handleDelete = async (id) => {
  const confirmed = window.confirm(
    'Are you sure you want to delete this document?'
  )

  if (!confirmed) return

  try {
   const response = await fetch(`${API_BASE_URL}/api/documents/${id}`, {
  method: 'DELETE',
  credentials: 'include',
})

    if (!response.ok) {
      throw new Error('Unable to delete document.')
    }

    setMessage('Document deleted successfully!')
    await fetchDocuments()
  } catch (err) {
    setError(err.message)
  }
}

const handleClearChatHistory = async () => {
  const confirmed = window.confirm(
    'Are you sure you want to delete all chat history?'
  )

  if (!confirmed) return

  try {
    const response = await fetch(`${API_BASE_URL}/api/chat/history`, {
      method: 'DELETE',
    })

    if (!response.ok) {
      throw new Error('Unable to clear chat history.')
    }

    setChatHistory([])
  } catch (err) {
    setError(err.message)
  }
}


const handleViewDocument = async (id) => {
  setDocumentLoading(true)
  setSelectedDocument(null)
  setError('')

  try {
    const response = await fetch(`${API_BASE_URL}/api/documents/${id}`, {
  credentials: 'include'
})

    if (!response.ok) {
      throw new Error('Unable to load document.')
    }

    const data = await response.json()
    setSelectedDocument(data)
  } catch (err) {
    setError(err.message)
  } finally {
    setDocumentLoading(false)
  }
}


const handleAskAI = async (event) => {
  event.preventDefault()
if (chatLoading) return
  if (!question.trim()) return

  setChatLoading(true)
  setChatAnswer(null)
  setChatError('')

  try {
   const response = await fetch(`${API_BASE_URL}/api/chat/ask`, {
      method: 'POST',
      credentials: 'include',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        question: question,
      }),
    })

    if (!response.ok) {
      throw new Error('Unable to get an AI answer.')
    }

    const data = await response.json()
    setChatAnswer(data)
    await fetchChatHistory()
  } catch (err) {
    setChatError(err.message)
  } finally {
    setChatLoading(false)
  }
}

const fetchChatHistory = async () => {
  setChatHistory([]);
  setHistoryLoading(true);

  try {
    const response = await fetch(
      `${API_BASE_URL}/api/chat/history`,
      { credentials: 'include' }
    );

    if (!response.ok) {
      throw new Error('Unable to load chat history');
    }

    const data = await response.json();
    setChatHistory(data);
  } catch (err) {
    setChatHistory([]);
    console.error(err.message);
  } finally {
    setHistoryLoading(false);
  }
};
if (checkingSession) {
  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-950 text-white">
      <p className="text-lg">Loading KnowFlow...</p>
    </div>
  );
}

if (!user) {
  return (
    <Auth
      onLogin={(userData) => {
        setDocuments([]);
        setChatHistory([]);
        setSelectedDocument(null);
        setError('');
        setLoading(true);
        setUser(userData);
      }}
    />
  );
}
  return (
    <div className={`min-h-screen flex ${
  darkMode
    ? 'bg-slate-950 text-white'
    : 'bg-slate-100 text-slate-900'
}`}>

      <aside className={`w-64 border-r p-6 hidden md:block ${
  darkMode
    ? 'bg-slate-900 border-slate-800 text-white'
    : 'bg-white border-slate-200 text-slate-900'
}`}>
        <h1 className="text-2xl font-bold mb-2">✧ KnowFlow</h1>
        <p className={`text-xs mb-12 ${darkMode ? 'text-slate-400' : 'text-slate-500'}`}>
          AI Document Intelligence
        </p>
        <p className="text-xs text-slate-500 mb-4">WORKSPACE</p>
        <div className="bg-violet-600 rounded-xl p-3">▦ Dashboard</div>
        <div className="text-slate-400 p-3">▤ My Documents</div>
        <div className="text-slate-400 p-3">✧ AI Assistant</div>
        <div className="text-slate-400 p-3">◷ Chat History</div>
      </aside>

      <main className="flex-1 p-6 md:p-10">

        <header className="mb-10">
          <p className="text-sm text-slate-400">Workspace / Dashboard</p>
          <h2 className="text-3xl font-bold mt-2">Dashboard</h2>
          <button
  onClick={() => setDarkMode(!darkMode)}
  className="mt-4 px-4 py-2 rounded-lg bg-violet-600 hover:bg-violet-700 font-semibold"
>
  {darkMode ? '☀️ Light Mode' : '🌙 Dark Mode'}
</button>
        </header>

        <section className="rounded-2xl p-8 mb-8 bg-gradient-to-r from-violet-700 to-indigo-700">
  <div className="flex justify-between items-start gap-4">
    <div>
      <p className="text-sm text-violet-200 mb-2">
        YOUR AI-POWERED WORKSPACE
      </p>

      <h2 className="text-3xl font-bold mb-3">
        Welcome to KnowFlow ✨
      </h2>

      <p className="text-violet-100">
        Upload documents, discover insights, and ask questions
        using AI-powered document intelligence.
      </p>
    </div>

    <button
      onClick={handleLogout}
      className="px-4 py-2 bg-red-600 hover:bg-red-700 text-white rounded-lg font-semibold"
    >
      Logout
    </button>
  </div>
</section>

        <section className="grid grid-cols-1 sm:grid-cols-2 gap-5 mb-8">
          <div className="${darkMode ? 'bg-slate-900 border-slate-800' : 'bg-white border-slate-200'} border rounded-2xl p-6">
           <p className={darkMode ? 'text-slate-400' : 'text-slate-600'}>Total Documents</p>
            <h2 className="text-4xl font-bold mt-3">
              {loading ? '...' : documents.length}
            </h2>
           <p className={`text-xs mt-2 ${darkMode ? 'text-slate-500' : 'text-slate-600'}`}>Uploaded PDF files</p>
          </div>

          <div className="${darkMode ? 'bg-slate-900 border-slate-800' : 'bg-white border-slate-200'} border rounded-2xl p-6">
            <p className={darkMode ? 'text-slate-400' : 'text-slate-600'}>AI Technology</p>
            <h2 className="text-4xl font-bold mt-3">RAG</h2>
           <p className={`text-xs mt-2 ${darkMode ? 'text-slate-500' : 'text-slate-600'}`}>
              Retrieval Augmented Generation
            </p>
          </div>
          <div className="${darkMode ? 'bg-slate-900 border-slate-800' : 'bg-white border-slate-200'} border rounded-2xl p-6">
  <p className={darkMode ? 'text-slate-400' : 'text-slate-600'}>Total Storage Used</p>
  <h2 className="text-4xl font-bold mt-3">
    {totalStorageMB} MB
  </h2>
  <p className={`text-xs mt-2 ${darkMode ? 'text-slate-500' : 'text-slate-600'}`}>
    Storage occupied by PDFs
  </p>
</div>

<div className="${darkMode ? 'bg-slate-900 border-slate-800' : 'bg-white border-slate-200'} border rounded-2xl p-6">
  <p className={darkMode ? 'text-slate-400' : 'text-slate-600'}>Average File Size</p>
  <h2 className="text-4xl font-bold mt-3">
    {averageFileSize} MB
  </h2>
  <p className={`text-xs mt-2 ${darkMode ? 'text-slate-500' : 'text-slate-600'}`}>
    Average PDF size
  </p>
</div>
        </section>

        <section className="${darkMode ? 'bg-slate-900 border-slate-800' : 'bg-white border-slate-200'} border rounded-2xl p-7 mb-8">
          <h2 className="text-xl font-bold mb-2">Upload Documents</h2>
          <p className={`text-sm mb-6 ${darkMode ? 'text-slate-400' : 'text-slate-600'}`}>
            Select a PDF file to add it to your AI knowledge base.
          </p>

          <label className="block border-2 border-dashed border-slate-700 rounded-xl p-10 text-center cursor-pointer hover:border-violet-500 transition">
            <div className="text-4xl mb-3">☁️</div>
            <p className="font-semibold">
              {uploading ? 'Uploading PDF...' : 'Click here to select a PDF'}
            </p>
            <p className="text-sm text-slate-400 mt-2">
              PDF files only
            </p>
            <input
              type="file"
              accept="application/pdf,.pdf"
              className="hidden"
              onChange={handleUpload}
              disabled={uploading}
            />
                    </label>

          {uploading && (
            <div className="mt-5">
              <div className="flex justify-between text-sm text-slate-300 mb-2">
               <span>
  {uploadProgress === 100
    ? 'Processing PDF...'
    : 'Uploading PDF...'}
</span>
                <span>{uploadProgress}%</span>
              </div>

              <div className="w-full bg-slate-700 rounded-full h-3 overflow-hidden">
                <div
                  className="bg-violet-500 h-3 rounded-full transition-all duration-200"
                  style={{
  width: uploadProgress === 100 ? '70%' : `${uploadProgress}%`,
}}
                ></div>
              </div>
            </div>
          )}

          {message && (
            <p className="text-green-400 mt-4">{message}</p>
          )}

          {error && (
            <p className="text-red-400 mt-4">{error}</p>
          )}
        </section>
         
         
<section className="${darkMode ? 'bg-slate-900 border-slate-800' : 'bg-white border-slate-200'} border rounded-2xl p-7 mb-8">
  <h2 className="text-xl font-bold mb-2">✧ AI Assistant</h2>

  <p className={`text-sm mb-6 ${darkMode ? 'text-slate-400' : 'text-slate-600'}`}>
  Ask anything about your uploaded PDF documents.
</p>

  <form onSubmit={handleAskAI}>
    <textarea
      value={question}
      onChange={(e) => setQuestion(e.target.value)}
      placeholder="Example: What are the main objectives of the sustainability tracker?"
      className="w-full bg-slate-800 border border-slate-700 rounded-xl p-4 text-white outline-none focus:border-violet-500"
      rows="3"
    />

    <button
      type="submit"
      disabled={chatLoading || !question.trim()}
      className="mt-4 bg-violet-600 hover:bg-violet-700 disabled:opacity-50 px-6 py-3 rounded-xl font-semibold"
    >
      {chatLoading ? 'Thinking...' : 'Ask KnowFlow AI →'}
    </button>
  </form>

  {chatError && (
    <p className="text-red-400 mt-4">{chatError}</p>
  )}

  {chatAnswer && (
    <div className="mt-6 p-5 bg-slate-800 rounded-xl">
      <h3 className="font-bold text-violet-300 mb-3">
        AI Answer
      </h3>

      <p className="text-slate-200 whitespace-pre-wrap">
        {chatAnswer.answer}
      </p>

      {chatAnswer.sources && (
        <div className="mt-5 border-t border-slate-700 pt-4">
          <h4 className="font-semibold mb-2">Sources</h4>

          {chatAnswer.sources.map((source, index) => (
            <div key={index} className="text-sm text-slate-400 mb-2">
              {source.fileName || 'Uploaded document'}
              {source.chunkIndex != null &&
                ` · Chunk ${source.chunkIndex}`}
            </div>
          ))}
        </div>
      )}
    </div>
  )}
</section>
             

<section className="${darkMode ? 'bg-slate-900 border-slate-800' : 'bg-white border-slate-200'} border rounded-2xl p-7 mb-8">

  
<div className="flex justify-between items-center mb-6">
  <div>
    <h2 className="text-xl font-bold">◷ Chat History</h2>
    <p className={`text-sm mt-1 ${darkMode ? 'text-slate-400' : 'text-slate-600'}`}>
  Your previous AI conversations.
</p>
  </div>

  <div className="flex gap-3">
    <button
      onClick={fetchChatHistory}
      className="text-sm bg-violet-600 hover:bg-violet-700 px-4 py-2 rounded-lg"
    >
      Refresh
    </button>

    <button
      onClick={handleClearChatHistory}
      disabled={chatHistory.length === 0}
      className="text-sm bg-red-600 hover:bg-red-700 disabled:opacity-50 px-4 py-2 rounded-lg"
    >
      Clear History
    </button>
  </div>
</div>


  {historyLoading && (
    <p className="text-slate-400">Loading chat history...</p>
  )}

  {!historyLoading && chatHistory.length === 0 && (
    <p className="text-slate-400">No previous conversations yet.</p>
  )}

  {chatHistory.map((chat) => (
    <div
      key={chat.id}
      className="border-b border-slate-800 py-5"
    >
      <p className="font-semibold text-violet-300">
        Q: {chat.question}
      </p>

      <p className="text-sm text-slate-300 mt-3 whitespace-pre-wrap">
        {chat.answer}
      </p>

      <p className="text-xs text-slate-500 mt-3">
        {new Date(chat.createdAt).toLocaleString()}
      </p>
    </div>
  ))}

</section>


        <section className="${darkMode ? 'bg-slate-900 border-slate-800' : 'bg-white border-slate-200'} border rounded-2xl p-7">
          <h2 className="text-xl font-bold mb-2">My Documents</h2>
          <p className="text-sm text-slate-400 mb-6">
            Your uploaded documents.
          </p>
          <input
  type="text"
  placeholder="🔍 Search documents by filename..."
  value={searchTerm}
  onChange={(e) => setSearchTerm(e.target.value)}
  className="w-full bg-slate-800 border border-slate-700 rounded-xl p-3 mb-5 text-white outline-none focus:border-violet-500"
/>
<select
  value={sortOrder}
  onChange={(e) => setSortOrder(e.target.value)}
  className="w-full bg-slate-800 border border-slate-700 rounded-xl p-3 mb-5 text-white outline-none focus:border-violet-500"
>
  <option value="newest">Newest First</option>
  <option value="oldest">Oldest First</option>
  <option value="az">Name (A–Z)</option>
  <option value="za">Name (Z–A)</option>
</select>

          {loading && <p className="text-slate-400">Loading documents...</p>}

          {!loading && !error && documents.length === 0 && (
            <p className="text-slate-400">No documents uploaded yet.</p>
          )}

          {[...documents]
  .filter((doc) =>
    doc.fileName.toLowerCase().includes(searchTerm.toLowerCase())
  )
  .sort((a, b) => {
    if (sortOrder === 'newest') {
      return new Date(b.uploadedAt) - new Date(a.uploadedAt)
    }

    if (sortOrder === 'oldest') {
      return new Date(a.uploadedAt) - new Date(b.uploadedAt)
    }

    if (sortOrder === 'az') {
      return a.fileName.localeCompare(b.fileName)
    }

    if (sortOrder === 'za') {
      return b.fileName.localeCompare(a.fileName)
    }

    return 0
  })
  .map((doc) => (
            <div
              key={doc.id}
              className="flex items-center justify-between gap-4 border-b border-slate-800 py-4"
            >
              <div className="flex items-center gap-3 min-w-0">
                <span className="text-3xl">📄</span>
                <div className="min-w-0">
                  <p className="font-semibold truncate">{doc.fileName}</p>
                  <p className="text-xs text-slate-400 mt-1">
  {doc.fileSize
    ? `${(doc.fileSize / (1024 * 1024)).toFixed(2)} MB`
    : "Size unavailable"}
</p>
                  <p className="text-xs text-slate-400">
                    Document ID: {doc.id}
                  </p>
                </div>
              </div>
             
<div className="flex items-center gap-4">
  <button
    onClick={() => handleViewDocument(doc.id)}
    className="text-sm text-violet-400 hover:text-violet-300 font-semibold"
  >
    View
  </button>
  
   <a
 href={`${API_BASE_URL}/api/documents/${doc.id}/download`}
  className="text-sm text-green-400 hover:text-green-300 font-semibold"
  download
   >
  Download
   </a>
   
  <button
    onClick={() => handleDelete(doc.id)}
    className="text-sm text-red-400 hover:text-red-300 font-semibold"
  >
    Delete
  </button>
</div>

            </div>
          ))}
        </section>


{documentLoading && (
  <p className="text-slate-400 mt-4">
    Loading document...
  </p>
)}

{selectedDocument && (
  <section className="${darkMode ? 'bg-slate-900 border-slate-800' : 'bg-white border-slate-200'} border rounded-2xl p-7 mt-8">
    <div className="flex justify-between items-center gap-4 mb-4">
      <div>
        <h2 className="text-xl font-bold">Document Preview</h2>
        <p className="text-sm text-slate-400">
          {selectedDocument.fileName}
        </p>
      </div>

      <button
        onClick={() => setSelectedDocument(null)}
        className="text-sm text-red-400 hover:text-red-300 font-semibold"
      >
        Close
      </button>
    </div>

    <pre className="whitespace-pre-wrap text-sm text-slate-300 max-h-96 overflow-y-auto">
      {selectedDocument.extractedText}
    </pre>
  </section>
)}

        <footer className="text-center text-xs text-slate-500 mt-10">
          KnowFlow © 2026 · AI-Powered Document Intelligence
        </footer>

      </main>
    </div>
  )
}

export default App
