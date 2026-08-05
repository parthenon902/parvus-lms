import React, { useEffect, useState } from 'react';
import api from '../api/axios';
import type {
  CourseModuleSummary,
  ModuleElementHeader,
  MaterialElementDetail,
  AssignmentElementDetail
} from '../types';

interface CourseModulesStreamProps {
  courseId: number;
}

export const CourseModulesStream: React.FC<CourseModulesStreamProps> = ({ courseId }) => {
  const [modules, setModules] = useState<CourseModuleSummary[]>([]);
  const [loading, setLoading] = useState(true);
  const [expandedModuleId, setExpandedModuleId] = useState<number | null>(null);

  // Level 2 stubs per expanded module
  const [moduleElements, setModuleElements] = useState<Record<number, ModuleElementHeader[]>>({});
  const [loadingElements, setLoadingElements] = useState<Record<number, boolean>>({});

  // Level 3 modals detail state
  const [activeMaterial, setActiveMaterial] = useState<MaterialElementDetail | null>(null);
  const [activeAssignment, setActiveAssignment] = useState<AssignmentElementDetail | null>(null);
  const [loadingDetail, setLoadingDetail] = useState(false);

  // Level 1: Fetch modules list on load
  useEffect(() => {
    const fetchModules = async () => {
      setLoading(true);
      try {
        const res = await api.get<CourseModuleSummary[]>(`/courses/${courseId}/modules`);
        setModules(res.data || []);
      } catch (err) {
        console.error('Error fetching modules', err);
      } finally {
        setLoading(false);
      }
    };
    fetchModules();
  }, [courseId]);

  // Level 2: Fetch module elements stubs when expanding accordion
  const toggleModule = async (moduleId: number) => {
    if (expandedModuleId === moduleId) {
      setExpandedModuleId(null);
      return;
    }

    setExpandedModuleId(moduleId);

    // Fetch elements if not already loaded
    if (!moduleElements[moduleId]) {
      setLoadingElements(prev => ({ ...prev, [moduleId]: true }));
      try {
        const res = await api.get<ModuleElementHeader[]>(`/modules/${moduleId}/elements`);
        setModuleElements(prev => ({ ...prev, [moduleId]: res.data || [] }));
      } catch (err) {
        console.error('Error fetching module elements', err);
      } finally {
        setLoadingElements(prev => ({ ...prev, [moduleId]: false }));
      }
    }
  };

  // Level 3: Fetch detail content when clicking an element stub
  const openElementDetail = async (header: ModuleElementHeader) => {
    setLoadingDetail(true);
    try {
      if (header.type === 'MATERIAL') {
        const res = await api.get<MaterialElementDetail>(`/elements/materials/${header.id}`);
        setActiveMaterial(res.data);
      } else if (header.type === 'ASSIGNMENT') {
        const res = await api.get<AssignmentElementDetail>(`/elements/assignments/${header.id}`);
        setActiveAssignment(res.data);
      }
    } catch (err) {
      console.error('Error fetching element detail', err);
    } finally {
      setLoadingDetail(false);
    }
  };

  if (loading) {
    return (
      <div className="bg-gray-800 p-12 rounded-3xl border border-gray-700 text-center animate-pulse">
        <p className="text-gray-400 text-sm">Завантаження модулів курсу...</p>
      </div>
    );
  }

  if (modules.length === 0) {
    return (
      <div className="bg-gray-800 rounded-3xl border border-gray-700 overflow-hidden shadow-xl">
        <div className="p-5 border-b border-gray-700 bg-gray-800/50 flex justify-between items-center">
          <h2 className="text-xl font-bold flex items-center gap-3">
            <span className="text-blue-500 text-xl">🎞️</span>
            Навчальні Модули
          </h2>
          <span className="px-3 py-1 bg-gray-900 rounded-full text-xs text-gray-500 border border-gray-700">0 модулів</span>
        </div>
        <div className="p-16 text-center">
          <div className="w-16 h-16 bg-gray-900 rounded-2xl flex items-center justify-center text-3xl mx-auto mb-4 border border-gray-700">
            📦
          </div>
          <h3 className="text-lg font-bold mb-2">Наразі немає модулів</h3>
          <p className="text-xs text-gray-500 max-w-xs mx-auto">
            Викладач поки не додав навчальні модули та матеріали до этого курсу.
          </p>
        </div>
      </div>
    );
  }

  return (
    <div className="space-y-4">
      <div className="bg-gray-800 rounded-3xl border border-gray-700 overflow-hidden shadow-xl p-5 flex justify-between items-center">
        <h2 className="text-xl font-bold flex items-center gap-3">
          <span className="text-blue-500 text-xl">📚</span>
          Модулі курсу
        </h2>
        <span className="px-3 py-1 bg-gray-900 rounded-full text-xs text-blue-400 border border-gray-700 font-bold">
          Всього: {modules.length}
        </span>
      </div>

      {/* Level 1: Modules Accordion List */}
      <div className="space-y-3">
        {modules.map((module) => {
          const isExpanded = expandedModuleId === module.moduleId;
          const elements = moduleElements[module.moduleId] || [];
          const isLoadingElem = loadingElements[module.moduleId];

          return (
            <div
              key={module.moduleId}
              className="bg-gray-800 rounded-2xl border border-gray-700/80 overflow-hidden transition-all duration-300 shadow-md hover:border-gray-600"
            >
              {/* Module Header (Click to expand) */}
              <button
                onClick={() => toggleModule(module.moduleId)}
                className="w-full p-5 text-left flex justify-between items-center hover:bg-gray-700/30 transition-colors"
              >
                <div className="flex items-center gap-4">
                  <div className="w-10 h-10 rounded-xl bg-blue-500/10 flex items-center justify-center text-blue-400 font-bold border border-blue-500/20 text-sm">
                    #{module.orderIndex}
                  </div>
                  <div>
                    <h3 className="font-bold text-white text-base">{module.title}</h3>
                    {module.description && (
                      <p className="text-xs text-gray-400 mt-0.5">{module.description}</p>
                    )}
                  </div>
                </div>

                <div className="flex items-center gap-4">
                  <span className="px-3 py-1 bg-gray-900 rounded-full text-xs text-gray-400 border border-gray-700">
                    {module.elementsCount} уроков
                  </span>
                  <span className={`text-gray-400 transition-transform duration-300 ${isExpanded ? 'rotate-180' : ''}`}>
                    ▼
                  </span>
                </div>
              </button>

              {/* Level 2: Module Elements (Lesson Stubs) */}
              {isExpanded && (
                <div className="border-t border-gray-700/50 bg-gray-900/40 p-4 space-y-2 animate-in fade-in duration-300">
                  {isLoadingElem ? (
                    <p className="text-xs text-gray-500 py-4 text-center animate-pulse">
                      Завантаження списку уроків...
                    </p>
                  ) : elements.length === 0 ? (
                    <p className="text-xs text-gray-500 py-4 text-center italic">
                      У цьому модулі поки немає уроків.
                    </p>
                  ) : (
                    elements.map((header) => (
                      <div
                        key={header.id}
                        onClick={() => openElementDetail(header)}
                        className="p-3.5 rounded-xl bg-gray-800/80 border border-gray-700/60 hover:border-blue-500/50 hover:bg-gray-800 flex justify-between items-center cursor-pointer transition-all group"
                      >
                        <div className="flex items-center gap-3">
                          <span className="text-lg">
                            {header.type === 'ASSIGNMENT' ? '📝' : header.itemType === 'PDF' ? '📄' : '📖'}
                          </span>
                          <div>
                            <h4 className="text-sm font-semibold text-gray-200 group-hover:text-blue-400 transition-colors">
                              {header.title}
                            </h4>
                            <span className="text-[10px] text-gray-500 uppercase font-mono">
                              {header.type === 'ASSIGNMENT' ? 'Завдання' : `Матеріал • ${header.itemType || 'LECTURE'}`}
                            </span>
                          </div>
                        </div>

                        {header.type === 'ASSIGNMENT' && (
                          <div className="flex items-center gap-3">
                            {header.maxPoints && (
                              <span className="text-xs text-amber-400 bg-amber-500/10 px-2.5 py-1 rounded-lg border border-amber-500/20 font-bold">
                                {header.maxPoints} баллов
                              </span>
                            )}
                            <span className="text-xs text-emerald-400 bg-emerald-500/10 px-2.5 py-1 rounded-lg border border-emerald-500/20">
                              {header.submissionStatus === 'SUBMITTED' ? 'Здано' : 'Не здано'}
                            </span>
                          </div>
                        )}
                      </div>
                    ))
                  )}
                </div>
              )}
            </div>
          );
        })}
      </div>

      {/* Level 3: Material Detail Modal */}
      {activeMaterial && (
        <div className="fixed inset-0 bg-black/70 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-gray-800 rounded-3xl border border-gray-700 max-w-2xl w-full max-h-[85vh] overflow-y-auto shadow-2xl p-6 relative animate-in zoom-in-95 duration-200">
            <button
              onClick={() => setActiveMaterial(null)}
              className="absolute top-5 right-5 text-gray-400 hover:text-white text-xl"
            >
              ✕
            </button>
            <div className="flex items-center gap-3 mb-4">
              <span className="text-2xl">📖</span>
              <div>
                <h3 className="text-xl font-bold text-white">{activeMaterial.title}</h3>
                <span className="text-xs text-blue-400 font-mono uppercase">
                  Матеріал • {activeMaterial.itemType}
                </span>
              </div>
            </div>

            {activeMaterial.contentPath && (
              <div className="mb-4 p-4 bg-gray-900 rounded-2xl border border-gray-700 flex justify-between items-center">
                <span className="text-xs text-gray-400 truncate max-w-xs">
                  {activeMaterial.contentPath}
                </span>
                <a
                  href={activeMaterial.contentPath}
                  target="_blank"
                  rel="noreferrer"
                  className="px-4 py-2 bg-blue-600 hover:bg-blue-500 text-white rounded-xl text-xs font-bold transition-all"
                >
                  Відкрити файл ↗
                </a>
              </div>
            )}

            {activeMaterial.textBody ? (
              <div className="prose prose-invert max-w-none text-sm text-gray-300 leading-relaxed whitespace-pre-wrap bg-gray-900/50 p-5 rounded-2xl border border-gray-700/50">
                {activeMaterial.textBody}
              </div>
            ) : (
              !activeMaterial.contentPath && (
                <p className="text-xs text-gray-500 italic py-6 text-center">
                  Текст лекції не вказано.
                </p>
              )
            )}
          </div>
        </div>
      )}

      {/* Level 3: Assignment Detail Modal */}
      {activeAssignment && (
        <div className="fixed inset-0 bg-black/70 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-gray-800 rounded-3xl border border-gray-700 max-w-xl w-full shadow-2xl p-6 relative animate-in zoom-in-95 duration-200">
            <button
              onClick={() => setActiveAssignment(null)}
              className="absolute top-5 right-5 text-gray-400 hover:text-white text-xl"
            >
              ✕
            </button>
            <div className="flex items-center gap-3 mb-6">
              <span className="text-2xl">📝</span>
              <div>
                <h3 className="text-xl font-bold text-white">{activeAssignment.title}</h3>
                <span className="text-xs text-amber-400 font-mono uppercase">
                  Практичне завдання
                </span>
              </div>
            </div>

            <div className="grid grid-cols-2 gap-4 mb-6">
              <div className="bg-gray-900 p-4 rounded-2xl border border-gray-700">
                <span className="text-[10px] text-gray-500 uppercase font-black">Макс. балл</span>
                <p className="text-lg font-bold text-amber-400 mt-1">{activeAssignment.maxPoints} балів</p>
              </div>
              <div className="bg-gray-900 p-4 rounded-2xl border border-gray-700">
                <span className="text-[10px] text-gray-500 uppercase font-black">Дедлайн</span>
                <p className="text-xs font-bold text-gray-300 mt-2">
                  {activeAssignment.dueDate ? new Date(activeAssignment.dueDate).toLocaleString('uk-UA') : 'Без дедлайну'}
                </p>
              </div>
            </div>

            <div className="p-4 bg-emerald-500/10 border border-emerald-500/20 rounded-2xl text-center">
              <p className="text-xs text-emerald-400 font-bold">
                {activeAssignment.submitted ? '✓ Вы вже здали це завдання' : 'Форма сдачи решения доступна для студентов'}
              </p>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
