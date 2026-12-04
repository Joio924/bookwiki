<template>
  <admin-page
    kicker="LIBRARY"
    title="电子书管理"
    sub="维护海洋生物图鉴的名称、分类、封面与简介，点击「文档管理」可进入该书的目录编辑。"
  >
    <template #actions>
      <a-button type="primary" @click="add">
        <template #icon>
          <svg viewBox="0 0 24 24" width="14" height="14" fill="none" style="vertical-align:-2px">
            <path d="M12 5v14M5 12h14" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" />
          </svg>
        </template>
        新增电子书
      </a-button>
    </template>

    <div class="toolbar card">
      <div class="toolbar-left">
        <a-input
          v-model:value="param.name"
          placeholder="按名称搜索电子书"
          allow-clear
          class="search-input"
          @pressEnter="handleQuery({ page: 1, size: pagination.pageSize })"
        >
          <template #prefix>
            <svg viewBox="0 0 24 24" width="15" height="15" fill="none">
              <circle cx="11" cy="11" r="7" stroke="currentColor" stroke-width="1.9" />
              <path d="m16.5 16.5 4 4" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" />
            </svg>
          </template>
        </a-input>
        <a-button @click="handleQuery({ page: 1, size: pagination.pageSize })">查询</a-button>
      </div>
      <div class="toolbar-right">
        <span class="stat-inline">共 <b>{{ pagination.total }}</b> 本电子书</span>
      </div>
    </div>

    <div class="card table-card">
      <a-table
        :dataSource="ebooks"
        :columns="columns"
        :loading="loading"
        row-key="id"
        :pagination="false"
        size="middle"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'cover'">
            <div class="cover-cell">
              <a-image v-if="record.cover" :src="getImageUrl(record.cover)" :width="64" :height="46" class="cover-img" />
              <span v-else class="cover-none">无封面</span>
            </div>
          </template>

          <template v-else-if="column.key === 'name'">
            <div class="name-cell">
              <router-link :to="'/doc?ebookId=' + record.id" class="book-link">{{ record.name }}</router-link>
              <span class="id-hint">#{{ record.id }}</span>
            </div>
          </template>

          <template v-else-if="column.key === 'category'">
            <span class="tag-soft cat-tag" :title="getCategoryName(record.category2Id)">{{
              getCategoryName(record.category2Id)
            }}</span>
          </template>

          <template v-else-if="column.key === 'docCount'">
            <router-link :to="'/admin/doc?ebookId=' + record.id" class="count-link">
              {{ record.docCount }} 篇
            </router-link>
          </template>

          <template v-else-if="column.key === 'viewCount'">
            <span class="num">{{ record.viewCount }}</span>
          </template>

          <template v-else-if="column.key === 'voteCount'">
            <span class="num">{{ record.voteCount }}</span>
          </template>

          <template v-else-if="column.key === 'Action'">
            <div class="row-actions">
              <router-link :to="'/admin/doc?ebookId=' + record.id" class="icon-btn" title="文档管理">
                <svg viewBox="0 0 24 24" width="15" height="15" fill="none">
                  <path d="M4 5.5A1.5 1.5 0 0 1 5.5 4H11v16H5.5A1.5 1.5 0 0 1 4 18.5v-13Z" stroke="currentColor" stroke-width="1.7" />
                  <path d="M20 5.5A1.5 1.5 0 0 0 18.5 4H13v16h5.5a1.5 1.5 0 0 0 1.5-1.5v-13Z" stroke="currentColor" stroke-width="1.7" />
                </svg>
              </router-link>
              <a-button type="link" size="small" @click="edit(record)">编辑</a-button>
              <a-popconfirm title="确定要删除这本电子书吗？" ok-text="删除" cancel-text="取消" @confirm="handleDelete(record.id)">
                <a-button type="link" size="small" danger>删除</a-button>
              </a-popconfirm>
            </div>
          </template>
        </template>
      </a-table>

      <div class="pager">
        <a-pagination
          v-model:current="pagination.current"
          :page-size="pagination.pageSize"
          :total="pagination.total"
          :show-size-changer="false"
          show-less-items
          @change="onPageChange"
        />
      </div>
    </div>

    <!-- 编辑弹窗 -->
    <a-modal v-model:open="modalOpen" :title="modalTitle" :width="640" :footer="null" destroy-on-close>
      <a-form layout="vertical" class="edit-form">
        <div class="form-grid">
          <a-form-item label="封面">
            <a-upload
              v-model:file-list="fileList"
              name="file"
              :action="uploadAction"
              :headers="uploadHeaders"
              list-type="picture-card"
              :max-count="1"
              @change="handleUploadChange"
              @remove="handleUploadRemove"
            >
              <div v-if="fileList.length === 0" class="upload-empty">
                <svg viewBox="0 0 24 24" width="20" height="20" fill="none">
                  <path d="M12 6v12M6 12h12" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" />
                </svg>
                <span>上传封面</span>
              </div>
            </a-upload>
            <p class="form-hint">建议 16:10，jpg / png</p>
          </a-form-item>

          <div class="form-stack">
            <a-form-item label="名称" required>
              <a-input v-model:value="ebook.name" placeholder="例如：鲨鱼" />
            </a-form-item>
            <a-form-item label="分类" required>
              <a-cascader
                v-model:value="ebook.categoryIds"
                :options="level1"
                placeholder="请选择一级 / 二级分类"
                style="width: 100%"
              />
            </a-form-item>
          </div>
        </div>

        <a-form-item label="描述">
          <a-textarea v-model:value="ebook.description" :rows="3" placeholder="一句话介绍这本图鉴" />
        </a-form-item>

        <div class="modal-actions">
          <a-button @click="modalOpen = false">取消</a-button>
          <a-button type="primary" :loading="saving" @click="handleModalOk">保存</a-button>
        </div>
      </a-form>
    </a-modal>
  </admin-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, reactive, ref } from 'vue';
import axios from 'axios';
import { message } from 'ant-design-vue';
import { Tool } from '@/utils/tool';
import AdminPage from '@/components/admin-page.vue';
import store from '@/store';

const ebooks = ref<any[]>([]);
const categorys = ref<any[]>([]);
const level1 = ref<any[]>([]);
const loading = ref(false);
const saving = ref(false);
const modalOpen = ref(false);
const modalTitle = ref('新增电子书');
const fileList = ref<any[]>([]);

const pagination = reactive({ current: 1, pageSize: 5, total: 0 });
const param = reactive({ name: '' });
const ebook = reactive<any>({ id: undefined, name: '', category1Id: undefined, category2Id: undefined, categoryIds: [], description: '', cover: '' });

const uploadAction = computed(() => process.env.VUE_APP_SERVER + '/upload');
// 上传接口也走权限校验，需要带上登录 token
const uploadHeaders = computed(() => ({ token: store.state.user.token }));

const columns = [
  { title: '封面', key: 'cover', width: 100 },
  { title: '名称', key: 'name', width: 200 },
  { title: '分类', key: 'category', width: 130 },
  { title: '文档数', key: 'docCount', width: 100 },
  { title: '阅读数', key: 'viewCount', width: 100 },
  { title: '点赞数', key: 'voteCount', width: 100 },
  { title: '操作', key: 'Action', width: 190 }
];

const getImageUrl = (cover: string) => {
  if (Tool.isEmpty(cover)) return '';
  if (cover.startsWith('http')) return cover;
  return process.env.VUE_APP_SERVER + cover;
};

const getCategoryName = (category2Id: any) => {
  const second = categorys.value.find((c: any) => String(c.id) === String(category2Id));
  if (!second) return '未分类';
  const first = categorys.value.find((c: any) => String(c.id) === String(second.parent));
  return first ? `${first.name} · ${second.name}` : second.name;
};

const handleQueryCategory = () => {
  axios.get('/category/all').then((resp) => {
    if (resp.data.success) {
      categorys.value = resp.data.content || [];
      level1.value = mapOptions(Tool.array2Tree(categorys.value, 0));
    }
  }).catch((err) => console.error(err));
};

// 级联选择器统一使用 String 形式的 value，避免雪花 ID 精度/类型不一致导致回显成原始数字
const mapOptions = (nodes: any[]): any[] => nodes.map((n) => ({
  label: n.name,
  value: String(n.id),
  children: n.children ? mapOptions(n.children) : undefined
}));

const handleQuery = (params: { page?: number; size?: number } = {}) => {
  const page = params.page ?? pagination.current;
  const size = params.size ?? pagination.pageSize;
  loading.value = true;
  axios.get('/ebook/list', { params: { page, size, name: param.name } }).then((resp) => {
    const data = resp.data;
    if (data.success) {
      ebooks.value = data.content.list || [];
      pagination.total = Number(data.content.total) || 0;
      pagination.current = Number(data.content.page) || page;
    } else {
      message.error('查询失败：' + data.message);
    }
  }).catch((err) => {
    console.error(err);
    message.error('查询失败，请检查后端服务');
  }).finally(() => { loading.value = false; });
};

const onPageChange = (page: number) => {
  pagination.current = page;
  handleQuery({ page, size: pagination.pageSize });
};

const handleUploadChange = (info: any) => {
  fileList.value = info.fileList;
  if (info.file.status === 'done') {
    const resp = info.file.response;
    if (resp && resp.success) {
      ebook.cover = resp.content;
      info.file.url = getImageUrl(resp.content);
      message.success('封面上传成功');
    } else {
      message.error('封面上传失败：' + (resp ? resp.message : '未知错误'));
    }
  } else if (info.file.status === 'error') {
    message.error('封面上传失败，请确认「上传」接口可用');
  }
};

const handleUploadRemove = () => {
  ebook.cover = '';
  fileList.value = [];
};

const resetForm = () => {
  fileList.value = [];
  Object.assign(ebook, {
    id: undefined, name: '', category1Id: undefined, category2Id: undefined, categoryIds: [], description: '', cover: ''
  });
};

const edit = (record: any) => {
  Object.assign(ebook, Tool.copy(record));
  ebook.categoryIds = [String(record.category1Id), String(record.category2Id)];
  fileList.value = [];
  if (record.cover) {
    fileList.value = [{ uid: '-1', name: 'cover', status: 'done', url: getImageUrl(record.cover) }];
  }
  modalTitle.value = '编辑电子书';
  modalOpen.value = true;
};

const add = () => {
  resetForm();
  modalTitle.value = '新增电子书';
  modalOpen.value = true;
};

// 提交时把级联选择器的字符串 ID 还原成数字，保持与后端 Long 字段一致
const toId = (value: any) => (value === undefined || value === null || value === '' ? undefined : Number(value));

const handleModalOk = () => {
  if (!ebook.name) {
    message.warning('请填写电子书名称');
    return;
  }
  if (!ebook.categoryIds || ebook.categoryIds.length < 2) {
    message.warning('请选择一级和二级分类');
    return;
  }
  ebook.category1Id = toId(ebook.categoryIds[0]);
  ebook.category2Id = toId(ebook.categoryIds[1]);
  saving.value = true;
  axios.post('/ebook/save', ebook).then((resp) => {
    if (resp.data.success) {
      message.success('保存成功');
      modalOpen.value = false;
      handleQuery({ page: pagination.current, size: pagination.pageSize });
    } else {
      message.error('保存失败：' + resp.data.message);
    }
  }).catch((err) => {
    console.error(err);
    message.error('保存失败');
  }).finally(() => { saving.value = false; });
};

const handleDelete = (id: any) => {
  axios.delete('/ebook/delete/' + id).then((resp) => {
    if (resp.data.success) {
      message.success('删除成功');
      handleQuery({ page: pagination.current, size: pagination.pageSize });
    } else {
      message.error('删除失败：' + resp.data.message);
    }
  }).catch((err) => {
    console.error(err);
    message.error('删除失败');
  });
};

onMounted(() => {
  handleQueryCategory();
  handleQuery({ page: 1, size: pagination.pageSize });
});
</script>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 14px 16px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.toolbar-left { display: flex; align-items: center; gap: 10px; }

.search-input { width: 260px; }

.stat-inline { font-size: 12.5px; color: var(--ink-400); }

.stat-inline b { color: var(--ocean-600); font-size: 14px; }

/* 分类标签：两级名称可能较长，单行显示、超出省略 */
.cat-tag {
  display: inline-block;
  max-width: 196px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  vertical-align: middle;
}

.table-card { padding: 6px 6px 4px; }

.cover-cell { display: flex; align-items: center; }

.cover-img :deep(img) { border-radius: 8px; object-fit: cover; }

.cover-none {
  display: inline-block;
  padding: 4px 10px;
  border-radius: 8px;
  background: #f1f7fb;
  color: #9fb6c8;
  font-size: 11.5px;
}

.name-cell { display: flex; flex-direction: column; gap: 2px; }

.book-link { font-weight: 600; color: var(--ink-800); }

.book-link:hover { color: var(--ocean-600); }

.id-hint { font-size: 11px; color: #b3c6d4; }

.count-link { color: var(--ocean-600); font-weight: 600; }

.num { font-variant-numeric: tabular-nums; color: var(--ink-600); }

.row-actions { display: flex; align-items: center; gap: 2px; }

.icon-btn {
  width: 28px;
  height: 28px;
  display: grid;
  place-items: center;
  border-radius: 8px;
  color: var(--ink-500);
  border: 1px solid var(--line);
}

.icon-btn:hover { color: var(--ocean-600); border-color: #bae6fd; background: #f4fbff; }

.pager { display: flex; justify-content: flex-end; padding: 14px 14px 12px; }

.edit-form { padding-top: 4px; }

.form-grid { display: grid; grid-template-columns: 176px 1fr; gap: 20px; }

.form-stack { display: flex; flex-direction: column; }

.form-hint { margin: 8px 0 0; font-size: 11.5px; color: var(--ink-400); }

.upload-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  color: #9fb6c8;
  font-size: 11.5px;
}

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding-top: 6px;
  border-top: 1px solid var(--line);
  margin-top: 4px;
  padding-top: 16px;
}

@media (max-width: 720px) {
  .form-grid { grid-template-columns: 1fr; }
  .search-input { width: 100%; }
}
</style>
