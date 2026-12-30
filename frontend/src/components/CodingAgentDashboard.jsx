import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';

const API_BASE = '/api/v1/agent/code';

export default function CodingAgentDashboard() {
  const { taskId } = useParams();
  const navigate = useNavigate();

  const [mode, setMode] = useState('NEW_API');
  const [basePackage, setBasePackage] = useState('com.acme.billing');
  const [requirement, setRequirement] = useState('');

  const [tasks, setTasks] = useState([]);
  const [selectedTask, setSelectedTask] = useState(null);
  const [loadingTasks, setLoadingTasks] = useState(false);
  const [loadingDetail, setLoadingDetail] = useState(false);
  const [generating, setGenerating] = useState(false);
  const [error, setError] = useState(null);

  useEffect(() => {
    fetchTasks();
  }, []);

  useEffect(() => {
    if (!taskId) {
      setSelectedTask(null);
      return;
    }
    fetchTaskById(taskId);
  }, [taskId]);

  const fetchTasks = async () => {
    setLoadingTasks(true);
    setError(null);
    try {
      const res = await fetch(`${API_BASE}/tasks`);
      if (!res.ok) throw new Error(`Failed to fetch tasks (${res.status})`);
      const data = await res.json();
      const sorted = [...data].sort(
        (a, b) => new Date(b.createdAt) - new Date(a.createdAt)
      );
      setTasks(sorted);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoadingTasks(false);
    }
  };

  const fetchTaskById = async (id) => {
    setLoadingDetail(true);
    setError(null);
    try {
      const res = await fetch(`${API_BASE}/tasks/${id}`);
      if (!res.ok) throw new Error(`Failed to fetch task ${id} (${res.status})`);
      const data = await res.json();
      setSelectedTask(data);
    } catch (err) {
      setError(err.message);
      setSelectedTask(null);
    } finally {
      setLoadingDetail(false);
    }
  };

  const handleSelectTask = (id) => {
    navigate(`/tasks/${id}`);
  };

  const handleGenerate = async (e) => {
    e.preventDefault();
    if (!basePackage.trim() || !requirement.trim()) {
      setError('Base package and requirement description are required.');
      return;
    }

    setGenerating(true);
    setError(null);
    try {
      const res = await fetch(`${API_BASE}/generate`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          mode,
          basePackage: basePackage.trim(),
          requirement: requirement.trim(),
        }),
      });

      if (!res.ok) {
        const errBody = await res.json().catch(() => ({}));
        throw new Error(errBody.message || `Generation failed (${res.status})`);
      }

      const createdTask = await res.json();
      setTasks((prev) => [createdTask, ...prev]);
      setRequirement('');
      navigate(`/tasks/${createdTask.taskId}`);
    } catch (err) {
      setError(err.message);
    } finally {
      setGenerating(false);
    }
  };

  return (
    <div className="min-h-screen bg-slate-950 text-slate-100 p-6 font-sans">
      <div className="max-w-7xl mx-auto space-y-6">
        <header className="flex items-center justify-between border-b border-slate-800 pb-4">
          <div
            onClick={() => navigate('/')}
            className="cursor-pointer group"
          >
            <h1 className="text-2xl font-bold tracking-tight text-white group-hover:text-indigo-400 transition">
              Demo Coding Agent
            </h1>
            <p className="text-sm text-slate-400">
              Full-Stack Spring AI Code Generation Console
            </p>
          </div>
          <button
            onClick={fetchTasks}
            disabled={loadingTasks}
            className="px-3 py-1.5 text-sm rounded-md bg-slate-800 hover:bg-slate-700 text-slate-200 border border-slate-700 transition disabled:opacity-50"
          >
            {loadingTasks ? 'Refreshing...' : 'Refresh History'}
          </button>
        </header>

        {error && (
          <div className="p-4 rounded-lg bg-red-950/60 border border-red-800 text-red-200 text-sm flex justify-between items-center">
            <span>{error}</span>
            <button
              onClick={() => setError(null)}
              className="text-red-400 hover:text-white font-semibold ml-4"
            >
              Dismiss
            </button>
          </div>
        )}

        <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
          {/* Left Column */}
          <div className="lg:col-span-5 space-y-6">
            <form
              onSubmit={handleGenerate}
              className="bg-slate-900 border border-slate-800 rounded-xl p-5 space-y-4 shadow-lg"
            >
              <h2 className="text-lg font-semibold text-white">
                New Code Generation Task
              </h2>

              <div>
                <label className="block text-xs font-medium uppercase tracking-wider text-slate-400 mb-2">
                  Generation Mode
                </label>
                <div className="grid grid-cols-2 gap-2">
                  {['NEW_API', 'EXISTING_API'].map((option) => (
                    <button
                      type="button"
                      key={option}
                      onClick={() => setMode(option)}
                      className={`py-2 px-3 rounded-lg text-sm font-medium border transition ${
                        mode === option
                          ? 'bg-indigo-600 border-indigo-500 text-white'
                          : 'bg-slate-950 border-slate-800 text-slate-400 hover:text-slate-200'
                      }`}
                    >
                      {option}
                    </button>
                  ))}
                </div>
              </div>

              <div>
                <label className="block text-xs font-medium uppercase tracking-wider text-slate-400 mb-1">
                  Base Package
                </label>
                <input
                  type="text"
                  required
                  value={basePackage}
                  onChange={(e) => setBasePackage(e.target.value)}
                  placeholder="com.acme.billing"
                  className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-800 text-sm text-white focus:outline-none focus:border-indigo-500 font-mono"
                />
              </div>

              <div>
                <label className="block text-xs font-medium uppercase tracking-wider text-slate-400 mb-1">
                  Requirement Description
                </label>
                <textarea
                  rows={5}
                  required
                  value={requirement}
                  onChange={(e) => setRequirement(e.target.value)}
                  placeholder="Describe the entities, endpoints, validation rules, and business logic to generate..."
                  className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-800 text-sm text-white focus:outline-none focus:border-indigo-500"
                />
              </div>

              <button
                type="submit"
                disabled={generating}
                className="w-full py-2.5 px-4 rounded-lg bg-indigo-600 hover:bg-indigo-500 text-white font-medium text-sm transition disabled:opacity-50 flex items-center justify-center gap-2"
              >
                {generating ? (
                  <>
                    <span className="h-4 w-4 border-2 border-white border-t-transparent rounded-full animate-spin" />
                    Generating Full-Stack Code...
                  </>
                ) : (
                  'Generate API'
                )}
              </button>
            </form>

            {/* Task History */}
            <div className="bg-slate-900 border border-slate-800 rounded-xl p-5 shadow-lg">
              <div className="flex items-center justify-between mb-3">
                <h2 className="text-lg font-semibold text-white">Task History</h2>
                <span className="text-xs px-2 py-0.5 rounded-full bg-slate-800 text-slate-300">
                  {tasks.length}
                </span>
              </div>

              {tasks.length === 0 && !loadingTasks ? (
                <p className="text-sm text-slate-500 py-6 text-center">
                  No tasks generated yet. Submit a requirement above to begin.
                </p>
              ) : (
                <ul className="space-y-2 max-h-96 overflow-y-auto pr-1">
                  {tasks.map((task) => {
                    const isSelected = taskId === String(task.taskId);
                    return (
                      <li key={task.taskId}>
                        <button
                          onClick={() => handleSelectTask(task.taskId)}
                          className={`w-full text-left p-3 rounded-lg border transition ${
                            isSelected
                              ? 'bg-indigo-950/50 border-indigo-500'
                              : 'bg-slate-950 border-slate-800 hover:border-slate-700'
                          }`}
                        >
                          <div className="flex items-center justify-between gap-2">
                            <span className="text-xs font-mono text-indigo-400 truncate">
                              {task.basePackage}
                            </span>
                            <span
                              className={`text-[10px] px-2 py-0.5 rounded font-semibold ${
                                task.mode === 'NEW_API'
                                  ? 'bg-emerald-950 text-emerald-300 border border-emerald-800'
                                  : 'bg-amber-950 text-amber-300 border border-amber-800'
                              }`}
                            >
                              {task.mode}
                            </span>
                          </div>
                          <div className="flex items-center justify-between mt-2 text-xs text-slate-400">
                            <span>{task.generatedFiles?.length || 0} files</span>
                            <span>
                              {new Date(task.createdAt).toLocaleString()}
                            </span>
                          </div>
                        </button>
                      </li>
                    );
                  })}
                </ul>
              )}
            </div>
          </div>

          {/* Right Column: Task Output Viewer */}
          <div className="lg:col-span-7">
            <div className="bg-slate-900 border border-slate-800 rounded-xl p-6 shadow-lg min-h-[540px]">
              {loadingDetail ? (
                <div className="flex items-center justify-center h-96 text-slate-400 text-sm">
                  Loading task details...
                </div>
              ) : !selectedTask ? (
                <div className="flex flex-col items-center justify-center h-96 text-center space-y-2">
                  <p className="text-slate-300 font-medium">No Task Selected</p>
                  <p className="text-sm text-slate-500 max-w-md">
                    Generate a new API or select an existing task from the history
                    panel to inspect its summary and generated files.
                  </p>
                </div>
              ) : (
                <div className="space-y-6">
                  <div className="border-b border-slate-800 pb-4 flex flex-wrap items-start justify-between gap-4">
                    <div>
                      <div className="flex items-center gap-2">
                        <span
                          className={`text-xs px-2.5 py-0.5 rounded font-semibold ${
                            selectedTask.mode === 'NEW_API'
                              ? 'bg-emerald-950 text-emerald-300 border border-emerald-800'
                              : 'bg-amber-950 text-amber-300 border border-amber-800'
                          }`}
                        >
                          {selectedTask.mode}
                        </span>
                        <span className="text-xs font-mono text-slate-500">
                          ID: {selectedTask.taskId}
                        </span>
                      </div>
                      <h3 className="text-xl font-mono font-semibold text-white mt-2">
                        {selectedTask.basePackage}
                      </h3>
                    </div>
                    <div className="text-xs text-slate-400">
                      Created:{' '}
                      <span className="text-slate-200">
                        {new Date(selectedTask.createdAt).toLocaleString()}
                      </span>
                    </div>
                  </div>

                  <div>
                    <h4 className="text-xs font-medium uppercase tracking-wider text-slate-400 mb-2">
                      Agent Summary
                    </h4>
                    <div className="p-4 rounded-lg bg-slate-950 border border-slate-800 text-sm text-slate-200 whitespace-pre-wrap leading-relaxed">
                      {selectedTask.summary || 'No summary provided.'}
                    </div>
                  </div>

                  <div>
                    <h4 className="text-xs font-medium uppercase tracking-wider text-slate-400 mb-2">
                      Generated Files ({selectedTask.generatedFiles?.length || 0})
                    </h4>
                    {selectedTask.generatedFiles &&
                    selectedTask.generatedFiles.length > 0 ? (
                      <ul className="divide-y divide-slate-800 rounded-lg bg-slate-950 border border-slate-800 overflow-hidden">
                        {selectedTask.generatedFiles.map((filePath, idx) => (
                          <li
                            key={idx}
                            className="px-4 py-2.5 text-xs font-mono text-indigo-300 flex items-center gap-2 hover:bg-slate-900/80"
                          >
                            <span className="text-slate-500 select-none">
                              {String(idx + 1).padStart(2, '0')}
                            </span>
                            <span className="truncate">{filePath}</span>
                          </li>
                        ))}
                      </ul>
                    ) : (
                      <p className="text-sm text-slate-500">
                        No files recorded for this task.
                      </p>
                    )}
                  </div>
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
