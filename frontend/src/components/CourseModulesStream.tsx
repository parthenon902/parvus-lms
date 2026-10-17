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
  userRole?: string | null;
}

export const CourseModulesStream: React.FC<CourseModulesStreamProps> = ({ courseId, userRole }) => {
  const [modules, setModules] = useState<CourseModuleSummary[]>([]);
  const [loading, setLoading] = useState(true);
  const [expandedModuleId, setExpandedModuleId] = useState<number | null>(null);

  // Level 2 stubs per expanded module
  const [moduleElements, setModuleElements] = useState<Record<number, ModuleElementHeader[]>>({});
  const [loadingElements, setLoadingElements] = useState<Record<number, boolean>>({});

  // Level 3 modals detail state
  const [activeMaterial, setActiveMaterial] = useState<MaterialElementDetail | null>(null);
  const [activeAssignment, setActiveAssignment] = useState<AssignmentElementDetail | null>(null);
  void activeAssignment;

  // Form Modals for creation
  const [showAddModuleModal, setShowAddModuleModal] = useState(false);
  const [newModuleTitle, setNewModuleTitle] = useState('');
  const [newModuleDesc, setNewModuleDesc] = useState('');

  const [addMaterialModuleId, setAddMaterialModuleId] = useState<number | null>(null);
  const [newMatTitle, setNewMatTitle] = useState('');
  const [newMatItemType, setNewMatItemType] = useState<'LECTURE' | 'PDF' | 'LINK' | 'VIDEO'>('LECTURE');
  const [newMatTextBody, setNewMatTextBody] = useState('');
  const [newMatContentPath, setNewMatContentPath] = useState('');
  const [uploadingFile, setUploadingFile] = useState(false);
  const [uploadSuccessMessage, setUploadSuccessMessage] = useState('');

  const storedUserRole = localStorage.getItem('user_role') || '';
  const token = localStorage.getItem('jwt_token');

  let isStudentOnly = userRole === 'STUDENT' || storedUserRole === 'ROLE_STUDENT' || storedUserRole === 'STUDENT';

  if (token) {
    try {
      const base64Url = token.split('.')[1];
      const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
      const jsonPayload = decodeURIComponent(atob(base64).split('').map(c => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2)).join(''));
      const payload = JSON.parse(jsonPayload);
      const roles = payload.roles || payload.role || [];
      const rolesArray = Array.isArray(roles) ? roles : [roles];
      
      const hasTeacherOrAdmin = rolesArray.some((r: string) => 
        String(r).toUpperCase().includes('ADMIN') || 
        String(r).toUpperCase().includes('TEACHER')
      );

      if (hasTeacherOrAdmin) {
        isStudentOnly = false;
      }
    } catch (e) {
      console.error('Error parsing token', e);
    }
  }

  const isAdminOrTeacher = !isStudentOnly;

  // Fetch modules list on load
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

  useEffect(() => {
    fetchModules();
  }, [courseId]);

  // Level 2: Fetch module elements stubs when expanding accordion
  const toggleModule = async (moduleId: number) => {
    if (expandedModuleId === moduleId) {
      setExpandedModuleId(null);
      return;
    }

    setExpandedModuleId(moduleId);
    fetchModuleElements(moduleId);
  };

  const fetchModuleElements = async (moduleId: number) => {
    setLoadingElements(prev => ({ ...prev, [moduleId]: true }));
    try {
      const res = await api.get<ModuleElementHeader[]>(`/modules/${moduleId}/elements`);
      setModuleElements(prev => ({ ...prev, [moduleId]: res.data || [] }));
    } catch (err) {
      console.error('Error fetching module elements', err);
    } finally {
      setLoadingElements(prev => ({ ...prev, [moduleId]: false }));
    }
  };

  // Level 3: Fetch detail content when clicking an element stub
  const openElementDetail = async (header: ModuleElementHeader) => {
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
    }
  };

  // Handler: Create new Module
  const handleCreateModule = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!newModuleTitle.trim()) return;

    try {
      await api.post(`/courses/${courseId}/modules`, {
        title: newModuleTitle,
        description: newModuleDesc,
        orderIndex: modules.length + 1
      });
      setShowAddModuleModal(false);
      setNewModuleTitle('');
      setNewModuleDesc('');
      fetchModules();
    } catch (err) {
      console.error('Error creating module', err);
      alert('Помилка створення модуля');
    }
  };

  // Handler: Upload File to MinIO S3
  const handleFileUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    setUploadingFile(true);
    setUploadSuccessMessage('');
    const formData = new FormData();
    formData.append('file', file);

    try {
      const res = await api.post<{ objectKey: string; downloadUrl: string }>('/files/upload?folder=materials', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      });
      setNewMatContentPath(res.data.objectKey);
      setUploadSuccessMessage(`✓ Файл ${file.name} успішно завантажено в MinIO!`);
    } catch (err) {
      console.error('Error uploading file to S3', err);
      alert('Помилка завантаження файлу в MinIO S3');
    } finally {
      setUploadingFile(false);
    }
  };

  // Handler: Create Material Element in Module
  const handleCreateMaterial = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!addMaterialModuleId || !newMatTitle.trim()) return;

    try {
      await api.post(`/modules/${addMaterialModuleId}/materials`, {
        title: newMatTitle,
        itemType: newMatItemType,
        textBody: newMatTextBody,
        contentPath: newMatContentPath,
        orderIndex: (moduleElements[addMaterialModuleId]?.length || 0) + 1
      });

      const targetModId = addMaterialModuleId;
      setAddMaterialModuleId(null);
      setNewMatTitle('');
      setNewMatTextBody('');
      setNewMatContentPath('');
      setUploadSuccessMessage('');
      fetchModuleElements(targetModId);
      fetchModules();
    } catch (err) {
      console.error('Error creating material element', err);
      alert('Помилка створення матеріалу');
    }
  };

  if (loading) {
    return (
      <div className="bg-gray-800 p-12 rounded-3xl border border-gray-700 text-center animate-pulse">
        <p className="text-gray-400 text-sm">Завантаження модулів курсу...</p>
      </div>
    );
  }

  return (
    <div className="space-y-4">
      {/* Header bar */}
      <div className="bg-gray-800 rounded-3xl border border-gray-700 overflow-hidden shadow-xl p-5 flex justify-between items-center">
        <h2 className="text-xl font-bold flex items-center gap-3">
          <span className="text-blue-500 text-xl">📚</span>
          Модулі курсу
        </h2>
        <div className="flex items-center gap-3">
          <span className="px-3 py-1 bg-gray-900 rounded-full text-xs text-blue-400 border border-gray-700 font-bold">
            Всього: {modules.length}
          </span>
          {isAdminOrTeacher && (
            <button
              onClick={() => setShowAddModuleModal(true)}
              className="px-4 py-2 bg-blue-600 hover:bg-blue-500 text-white rounded-xl text-xs font-bold transition-all flex items-center gap-2 shadow-lg shadow-blue-500/20"
            >
              <span>+</span> Створити модуль
            </button>
          )}
        </div>
      </div>

      {/* Modules Accordion List */}
      {modules.length === 0 ? (
        <div className="bg-gray-800 rounded-3xl border border-gray-700 p-12 text-center">
          <div className="w-16 h-16 bg-gray-900 rounded-2xl flex items-center justify-center text-3xl mx-auto mb-4 border border-gray-700">
            📦
          </div>
          <h3 className="text-lg font-bold mb-2">Наразі немає модулів</h3>
          <p className="text-xs text-gray-500 max-w-xs mx-auto mb-4">
            Викладач поки не додав навчальні модули та матеріали до цього курсу.
          </p>
          {isAdminOrTeacher && (
            <button
              onClick={() => setShowAddModuleModal(true)}
              className="px-4 py-2 bg-blue-600 hover:bg-blue-500 text-white rounded-xl text-xs font-bold transition-all"
            >
              + Додати перший модуль
            </button>
          )}
        </div>
      ) : (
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
                <div className="p-5 flex justify-between items-center hover:bg-gray-700/30 transition-colors">
                  <button
                    onClick={() => toggleModule(module.moduleId)}
                    className="flex items-center gap-4 flex-1 text-left"
                  >
                    <div className="w-10 h-10 rounded-xl bg-blue-500/10 flex items-center justify-center text-blue-400 font-bold border border-blue-500/20 text-sm">
                      #{module.orderIndex}
                    </div>
                    <div>
                      <h3 className="font-bold text-white text-base">{module.title}</h3>
                      {module.description && (
                        <p className="text-xs text-gray-400 mt-0.5">{module.description}</p>
                      )}
                    </div>
                  </button>

                  <div className="flex items-center gap-3">
                    {isAdminOrTeacher && (
                      <button
                        onClick={() => setAddMaterialModuleId(module.moduleId)}
                        className="px-3 py-1.5 bg-gray-700 hover:bg-gray-600 text-blue-300 rounded-lg text-xs font-semibold border border-gray-600 transition-all flex items-center gap-1"
                        title="Додати урок чи файл"
                      >
                        <span>+</span> Додати урок
                      </button>
                    )}
                    <button
                      onClick={() => toggleModule(module.moduleId)}
                      className="flex items-center gap-2 px-3 py-1 bg-gray-900 rounded-full text-xs text-gray-400 border border-gray-700"
                    >
                      <span>{module.elementsCount} уроків</span>
                      <span className={`transition-transform duration-300 ${isExpanded ? 'rotate-180' : ''}`}>
                        ▼
                      </span>
                    </button>
                  </div>
                </div>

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
                              {header.type === 'ASSIGNMENT' ? '📝' : header.itemType === 'PDF' ? '📄' : header.itemType === 'VIDEO' ? '🎥' : '📖'}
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
                                  {header.maxPoints} балів
                                </span>
                              )}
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
      )}

      {/* Level 3: Material Detail Modal (PDF / Text / Download) */}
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
              <span className="text-2xl">
                {activeMaterial.itemType === 'PDF' ? '📄' : activeMaterial.itemType === 'VIDEO' ? '🎥' : '📖'}
              </span>
              <div>
                <h3 className="text-xl font-bold text-white">{activeMaterial.title}</h3>
                <span className="text-xs text-blue-400 font-mono uppercase">
                  Матеріал • {activeMaterial.itemType}
                </span>
              </div>
            </div>

            {/* Presigned Download Button for MinIO S3 files */}
            {(activeMaterial.downloadUrl || activeMaterial.contentPath) && (
              <div className="mb-5 p-4 bg-gray-900 rounded-2xl border border-gray-700 flex justify-between items-center gap-4">
                <div>
                  <span className="text-xs text-gray-400 block font-bold">Прикріплений файл:</span>
                  <span className="text-[11px] text-gray-500 truncate max-w-xs block font-mono">
                    {activeMaterial.contentPath}
                  </span>
                </div>
                <a
                  href={activeMaterial.downloadUrl || `http://localhost:8080/api/files/download-url?objectKey=${activeMaterial.contentPath}`}
                  target="_blank"
                  rel="noreferrer"
                  className="px-4 py-2.5 bg-blue-600 hover:bg-blue-500 text-white rounded-xl text-xs font-bold transition-all shadow-lg shadow-blue-500/20 flex items-center gap-2"
                >
                  <span>📥</span> Завантажити / Відкрити файл ↗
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

      {/* Modal: Create New Module */}
      {showAddModuleModal && (
        <div className="fixed inset-0 bg-black/70 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-gray-800 rounded-3xl border border-gray-700 max-w-md w-full p-6 relative shadow-2xl">
            <button
              onClick={() => setShowAddModuleModal(false)}
              className="absolute top-5 right-5 text-gray-400 hover:text-white"
            >
              ✕
            </button>
            <h3 className="text-lg font-bold text-white mb-4">Створити новий модуль</h3>
            <form onSubmit={handleCreateModule} className="space-y-4">
              <div>
                <label className="block text-xs font-bold text-gray-400 mb-1">Назва модуля</label>
                <input
                  type="text"
                  required
                  placeholder="напр. Модуль 1: Основы Java"
                  value={newModuleTitle}
                  onChange={(e) => setNewModuleTitle(e.target.value)}
                  className="w-full bg-gray-900 border border-gray-700 rounded-xl px-4 py-2.5 text-sm text-white focus:outline-none focus:border-blue-500"
                />
              </div>
              <div>
                <label className="block text-xs font-bold text-gray-400 mb-1">Опис модуля</label>
                <textarea
                  placeholder="Короткий опис про що цей модуль..."
                  value={newModuleDesc}
                  onChange={(e) => setNewModuleDesc(e.target.value)}
                  className="w-full bg-gray-900 border border-gray-700 rounded-xl px-4 py-2.5 text-sm text-white focus:outline-none focus:border-blue-500 h-24"
                />
              </div>
              <button
                type="submit"
                className="w-full py-3 bg-blue-600 hover:bg-blue-500 text-white rounded-xl font-bold text-sm transition-all"
              >
                Зберегти модуль
              </button>
            </form>
          </div>
        </div>
      )}

      {/* Modal: Add Material (Lesson) with File Upload to MinIO */}
      {addMaterialModuleId && (
        <div className="fixed inset-0 bg-black/70 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-gray-800 rounded-3xl border border-gray-700 max-w-lg w-full p-6 relative shadow-2xl max-h-[90vh] overflow-y-auto">
            <button
              onClick={() => setAddMaterialModuleId(null)}
              className="absolute top-5 right-5 text-gray-400 hover:text-white"
            >
              ✕
            </button>
            <h3 className="text-lg font-bold text-white mb-4">Додати новий урок/матеріал</h3>
            <form onSubmit={handleCreateMaterial} className="space-y-4">
              <div>
                <label className="block text-xs font-bold text-gray-400 mb-1">Назва уроку</label>
                <input
                  type="text"
                  required
                  placeholder="напр. Лекція 1.1: Переменні в Java"
                  value={newMatTitle}
                  onChange={(e) => setNewMatTitle(e.target.value)}
                  className="w-full bg-gray-900 border border-gray-700 rounded-xl px-4 py-2.5 text-sm text-white focus:outline-none focus:border-blue-500"
                />
              </div>

              <div>
                <label className="block text-xs font-bold text-gray-400 mb-1">Тип матеріалу</label>
                <select
                  value={newMatItemType}
                  onChange={(e) => setNewMatItemType(e.target.value as any)}
                  className="w-full bg-gray-900 border border-gray-700 rounded-xl px-4 py-2.5 text-sm text-white focus:outline-none focus:border-blue-500"
                >
                  <option value="LECTURE">Текстова лекція (LECTURE)</option>
                  <option value="PDF">Документ / Файл (PDF)</option>
                  <option value="VIDEO">Відео матеріал (VIDEO)</option>
                  <option value="LINK">Веб-посилання (LINK)</option>
                </select>
              </div>

              {/* Upload File to MinIO Section */}
              <div className="p-4 bg-gray-900/80 rounded-2xl border border-gray-700 space-y-2">
                <label className="block text-xs font-bold text-blue-400 flex items-center gap-2">
                  <span>☁️</span> Прикріпити файл в MinIO S3
                </label>
                <input
                  type="file"
                  onChange={handleFileUpload}
                  className="block w-full text-xs text-gray-400 file:mr-4 file:py-2 file:px-4 file:rounded-xl file:border-0 file:text-xs file:font-bold file:bg-blue-600 file:text-white hover:file:bg-blue-500 cursor-pointer"
                />
                {uploadingFile && (
                  <p className="text-xs text-amber-400 animate-pulse font-semibold">
                    ⏳ Завантажуємо файл в MinIO S3...
                  </p>
                )}
                {uploadSuccessMessage && (
                  <p className="text-xs text-emerald-400 font-bold">
                    {uploadSuccessMessage}
                  </p>
                )}
                {newMatContentPath && (
                  <p className="text-[11px] text-gray-500 font-mono">
                    S3 Key: {newMatContentPath}
                  </p>
                )}
              </div>

              <div>
                <label className="block text-xs font-bold text-gray-400 mb-1">Текст лекції (конспект)</label>
                <textarea
                  placeholder="Введіть текст конспекту уроку..."
                  value={newMatTextBody}
                  onChange={(e) => setNewMatTextBody(e.target.value)}
                  className="w-full bg-gray-900 border border-gray-700 rounded-xl px-4 py-2.5 text-sm text-white focus:outline-none focus:border-blue-500 h-24"
                />
              </div>

              <button
                type="submit"
                disabled={uploadingFile}
                className="w-full py-3 bg-blue-600 hover:bg-blue-500 disabled:bg-gray-700 text-white rounded-xl font-bold text-sm transition-all shadow-lg shadow-blue-500/20"
              >
                Опублікувати урок
              </button>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
