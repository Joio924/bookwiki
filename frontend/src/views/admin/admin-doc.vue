<template>
  <admin-page
    kicker="CONTENT"
    title="文档管理"
    sub="左侧维护文档目录结构，右侧编辑文档正文。排序值越小越靠前，父文档决定层级。"
  >
    <template #actions>
      <span v-if="route.query.ebookId" class="ctx-badge">电子书 #{{ route.query.ebookId }}</span>
      <a-button type="primary" @click="add">新增文档</a-button>
    </template>

    <div class="doc-admin">
      <!-- 目录 -->
      <div class="card tree-panel">
        <div class="panel-head">
          <h3>文档目录</h3>
          <span class="panel-count">{{ docs.length }} 篇</span>
        </div>
        <a-table
          :dataSource="level1"
          :columns="columns"
          :pagination="false"
          :loading="loading"
          row-key="id"
          size="small"
          :expandable="{ defaultExpandAllRows: true }"
          class="doc-tree-table"
        >
          <template #bodyCell="{ column, record }">
            <template v-if="column.key === 'name'">
              <span class="doc-name">{{ record.name }}</span>
            </template>
            <template v-else-if="column.key === 'Action'">
              <div class="row-actions">
                <a-button type="link" size="small" @click="edit(record)">编辑</a-button>
                <a-popconfirm
                  title="删除会连同子文档一起移除，确定吗？"
                  ok-text="删除"
                  cancel-text="取消"
                  @confirm="handleDelete(record)"
                >
                  <a-button type="link" size="small" danger>删除</a-button>
                </a-popconfirm>
              </div>
            </template>
          </template>
        </a-table>
        <div v-if="!docs.length" class="tree-empty">
          <p>这本电子书还没有文档，点击右上角「新增文档」开始。</p>
        </div>
      </div>

      <!-- 编辑 -->
      <div class="card editor-panel">
        <div class="panel-head">
          <h3>{{ editorTitle }}</h3>
          <span v-if="doc.id" class="panel-count">#{{ doc.id }}</span>
        </div>

        <a-form layout="vertical" class="doc-form">
          <div class="form-row">
            <a-form-item label="文档名称" required class="grow">
              <a-input v-model:value="doc.name" placeholder="例如：形态特征" />
            </a-form-item>
            <a-form-item label="父文档" class="grow">
              <a-tree-select
                v-model:value="doc.parent"
                :tree-data="treeSelectData"
                :field-names="{ label: 'label', value: 'value', children: 'children' }"
                :treeDefaultExpandAll="true"
                placeholder="无（作为顶级文档）"
                style="width: 100%"
              />
            </a-form-item>
            <a-form-item label="排序" class="sort-item">
              <a-input-number v-model:value="doc.sort" :min="0" :max="999" style="width: 100%" />
            </a-form-item>
          </div>

          <a-form-item label="正文" class="editor-item">
            <div class="editor-box">
              <Toolbar :editor="editorRef" :defaultConfig="toolbarConfig" mode="default" class="editor-toolbar" />
              <Editor
                :defaultConfig="editorConfig"
                mode="default"
                class="editor-body"
                @onCreated="handleCreated"
              />
            </div>
          </a-form-item>

          <div class="editor-actions">
            <a-button @click="resetForm">清空</a-button>
            <a-button type="primary" :loading="saving" @click="handleSave">保存文档</a-button>
          </div>
        </a-form>
      </div>
    </div>
  </admin-page>
</template>

<script lang="ts" setup>
import '@wangeditor/editor/dist/css/style.css';
import { onBeforeUnmount, onMounted, reactive, ref, shallowRef } from 'vue';
import { useRoute } from 'vue-router';
import axios from 'axios';
import { message } from 'ant-design-vue';
import { Tool } from '@/utils/tool';
import { Editor, Toolbar } from '@wangeditor/editor-for-vue';
import AdminPage from '@/components/admin-page.vue';

const route = useRoute();
const level1 = ref<any[]>([]);
const docs = ref<any[]>([]);
const loading = ref(false);
const saving = ref(false);
const editorTitle = ref('新增文档');
const treeSelectData = ref<any[]>([]);

const doc = reactive<any>({ id: undefined, name: '', parent: 0, ebookId: 0, sort: 0, content: '' });

const editorRef = shallowRef<any>(null);
const toolbarConfig = {};
const editorConfig = { placeholder: '请输入文档内容，支持加粗、列表、图片等富文本格式…' };

const columns = [
  { title: '文档名称', key: 'name' },
  { title: '操作', key: 'Action', width: 140 }
];

/* wangEditor */
const handleCreated = (editor: any) => {
  editorRef.value = editor;
};

onBeforeUnmount(() => {
  const editor = editorRef.value;
  if (editor == null) return;
  editor.destroy();
  editorRef.value = null;
});

/* 数据 */
const handleQuery = () => {
  loading.value = true;
  const url = route.query.ebookId ? '/doc/all/' + route.query.ebookId : '/doc/all';
  axios.get(url).then((resp) => {
    const data = resp.data;
    if (data.success) {
      docs.value = data.content || [];
      level1.value = Tool.array2Tree(docs.value, 0);
      // 新增默认落在当前电子书下
      if (!doc.id && route.query.ebookId) {
        doc.ebookId = route.query.ebookId;
      }
      // 初次进入时父文档下拉还没有数据，这里补一次，避免选到 0 时显示成数字
      if (!treeSelectData.value.length) {
        buildTreeSelect({ id: 0 });
      }
    } else {
      message.error('获取文档失败：' + data.message);
    }
  }).catch((err) => {
    console.error(err);
    message.error('获取文档失败，请检查后端服务');
  }).finally(() => { loading.value = false; });
};

const handleQueryContent = (id: string) => {
  if (!editorRef.value) return;
  axios.get('/content/findContent/' + id).then((resp) => {
    if (resp.data.success) {
      editorRef.value.setHtml(resp.data.content || '');
    }
  }).catch((err) => console.error(err));
};

/* 父文档下拉：先复制一份，再镜像禁用自身及子孙 */
const setDisable = (treeData: any[], id: any) => {
  treeData.forEach((item) => {
    if (String(item.value) === String(id)) {
      item.disabled = true;
    }
    if (item.children) setDisable(item.children, id);
  });
};

// 树选择器要求 label/value 结构，直接复用文档树的 id/name 会显示空白
const toTreeOptions = (nodes: any[]): any[] => nodes.map((n) => ({
  value: n.id,
  label: n.name,
  children: n.children ? toTreeOptions(n.children) : undefined
}));

const buildTreeSelect = (record: any) => {
  treeSelectData.value = [{ value: 0, label: '无（作为顶级文档）' }].concat(toTreeOptions(level1.value));
  setDisable(treeSelectData.value, record.id);
};

const edit = (record: any) => {
  Object.assign(doc, Tool.copy(record));
  doc.content = '';
  editorTitle.value = '编辑文档';
  buildTreeSelect(record);
  handleQueryContent(record.id);
};

const add = (record?: any) => {
  Object.assign(doc, {
    id: undefined,
    name: '',
    parent: record ? record.id : 0,
    ebookId: route.query.ebookId || 0,
    sort: 0,
    content: ''
  });
  editorTitle.value = '新增文档';
  buildTreeSelect({ id: 0 });
  if (editorRef.value) editorRef.value.setHtml('');
};

const resetForm = () => add();

/* 删除：收集整棵树枝 */
const getDeleteIds = (rows: any[], ids: any[], names: any[]) => {
  rows.forEach((row) => {
    ids.push(row.id);
    names.push(row.name);
    if (row.children) getDeleteIds(row.children, ids, names);
  });
};

const handleDelete = (record: any) => {
  const ids: any[] = [];
  const names: any[] = [];
  getDeleteIds([record], ids, names);
  axios.get('/doc/remove?ids=' + ids.join(',')).then((resp) => {
    if (resp.data.success) {
      message.success('已删除 ' + names.length + ' 篇文档');
      if (ids.some((id) => String(id) === String(doc.id))) {
        resetForm();
      }
      handleQuery();
    } else {
      message.error('删除失败：' + resp.data.message);
    }
  }).catch((err) => {
    console.error(err);
    message.error('删除失败');
  });
};

const handleSave = () => {
  if (!doc.name) {
    message.warning('请填写文档名称');
    return;
  }
  if (editorRef.value) {
    doc.content = editorRef.value.getHtml();
  }
  saving.value = true;
  axios.post('/doc/save', doc).then((resp) => {
    if (resp.data.success) {
      message.success('保存成功');
      if (!doc.id) resetForm();
      handleQuery();
    } else {
      message.error('保存失败：' + resp.data.message);
    }
  }).catch((err) => {
    console.error(err);
    message.error('保存失败');
  }).finally(() => { saving.value = false; });
};

onMounted(() => handleQuery());
</script>

<style scoped>
.ctx-badge {
  font-size: 12px;
  color: var(--ocean-600);
  background: #eaf7ff;
  border: 1px solid #cdeafb;
  padding: 5px 12px;
  border-radius: 999px;
}

.doc-admin {
  display: grid;
  grid-template-columns: 340px 1fr;
  gap: 18px;
  align-items: start;
}

.tree-panel { padding: 14px 8px 12px 14px; position: sticky; top: 86px; }

.panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 2px 8px 12px 2px;
  border-bottom: 1px solid var(--line);
  margin-bottom: 6px;
}

.panel-head h3 { margin: 0; font-size: 14px; font-weight: 700; color: var(--ink-900); }

.panel-count { font-size: 11.5px; color: var(--ink-400); }

.doc-tree-table :deep(.ant-table) { background: transparent; }

.doc-tree-table :deep(.ant-table-thead) { display: none; }

.doc-tree-table :deep(.ant-table-tbody > tr > td) { border-bottom: 1px dashed #eef5fa; padding: 7px 8px; }

.doc-name { font-size: 13px; color: var(--ink-700); }

.row-actions { display: flex; gap: 0; }

.tree-empty { padding: 26px 14px 20px; }

.tree-empty p { margin: 0; font-size: 12.5px; color: var(--ink-400); line-height: 1.7; }

.editor-panel { padding: 16px 18px 18px; min-width: 0; }

.doc-form { padding-top: 12px; }

.form-row { display: flex; gap: 16px; }

.form-row .grow { flex: 1; min-width: 0; }

.sort-item { width: 120px; }

.editor-item { margin-bottom: 14px; }

.editor-box {
  border: 1px solid var(--line);
  border-radius: 12px;
  overflow: hidden;
  background: #fff;
}

.editor-toolbar { border-bottom: 1px solid var(--line); background: #fafdff; }

.editor-body { height: 420px !important; overflow-y: auto; }

.editor-box :deep(.w-e-text-container) { background: #fff; }

.editor-box :deep(.w-e-text-placeholder) { color: #b6c9d8; font-style: normal; }

.editor-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding-top: 6px;
  border-top: 1px solid var(--line);
  padding-top: 16px;
}

@media (max-width: 1100px) {
  .doc-admin { grid-template-columns: 1fr; }
  .tree-panel { position: static; }
}

@media (max-width: 720px) {
  .form-row { flex-direction: column; gap: 0; }
  .sort-item { width: 100%; }
}
</style>
