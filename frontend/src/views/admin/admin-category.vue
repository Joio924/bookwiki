<template>
  <admin-page
    kicker="TAXONOMY"
    title="分类管理"
    sub="两级分类：一级分类作为分组，二级分类用于电子书归属。删除前会检查是否还有子分类。"
  >
    <template #actions>
      <a-button type="primary" @click="add">新增分类</a-button>
    </template>

    <div class="hint-row">
      <div class="hint-card card">
        <span class="hint-num">{{ level1.length }}</span>
        <div>
          <strong>一级分类</strong>
          <p>作为左侧导航分组展示</p>
        </div>
      </div>
      <div class="hint-card card">
        <span class="hint-num">{{ level2Count }}</span>
        <div>
          <strong>二级分类</strong>
          <p>电子书挂在这一层</p>
        </div>
      </div>
      <div class="hint-card card">
        <span class="hint-num">{{ level1.length + level2Count }}</span>
        <div>
          <strong>分类总数</strong>
          <p>parent 字段构成树结构</p>
        </div>
      </div>
    </div>

    <div class="card table-card">
      <a-table
        :dataSource="level1"
        :columns="columns"
        :pagination="false"
        :loading="loading"
        row-key="id"
        size="middle"
        :expanded-row-keys="expandedKeys"
        @expanded-rows-change="handleExpand"
        :expandable="{ defaultExpandAllRows: true }"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'name'">
            <span class="cat-name" :class="{ root: String(record.parent) === '0' }">{{ record.name }}</span>
          </template>

          <template v-else-if="column.key === 'parent'">
            <span v-if="String(record.parent) === '0'" class="tag-soft teal">顶级</span>
            <span v-else class="tag-soft">{{ getParentName(record.parent) }}</span>
          </template>

          <template v-else-if="column.key === 'sort'">
            <span class="num">{{ record.sort }}</span>
          </template>

          <template v-else-if="column.key === 'children'">
            <span class="num">{{ record.children ? record.children.length : 0 }}</span>
          </template>

          <template v-else-if="column.key === 'Action'">
            <div class="row-actions">
              <a-button type="link" size="small" @click="edit(record)">编辑</a-button>
              <a-popconfirm
                title="确定要删除该分类吗？"
                ok-text="删除"
                cancel-text="取消"
                @confirm="handleDelete(record.id)"
              >
                <a-button type="link" size="small" danger>删除</a-button>
              </a-popconfirm>
            </div>
          </template>
        </template>
      </a-table>
    </div>

    <a-modal v-model:open="modalOpen" :title="modalTitle" :width="500" :footer="null" destroy-on-close>
      <a-form layout="vertical" class="edit-form">
        <a-form-item label="分类名称" required>
          <a-input v-model:value="category.name" placeholder="例如：软骨鱼类" />
        </a-form-item>
        <a-form-item label="父分类">
          <a-select v-model:value="category.parent" style="width: 100%">
            <a-select-option :value="0">无（作为一级分类）</a-select-option>
            <a-select-option v-for="c in level1" :key="c.id" :value="c.id" :disabled="category.id === c.id">
              {{ c.name }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="排序">
          <a-input-number v-model:value="category.sort" :min="0" :max="999" style="width: 160px" />
          <span class="form-hint" style="margin-left: 10px">数字越小越靠前</span>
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

const level1 = ref<any[]>([]);
// 一级分类默认全部展开（数据是异步回来的，defaultExpandAllRows 只在首渲染生效，这里手动控一次）
const expandedKeys = ref<string[]>([]);
const handleExpand = (keys: string[]) => {
  expandedKeys.value = keys;
};
const categorys = ref<any[]>([]);
const loading = ref(false);
const saving = ref(false);
const modalOpen = ref(false);
const modalTitle = ref('新增分类');

const category = reactive<any>({ id: undefined, name: '', parent: '0', sort: 0 });

const level2Count = computed(() => level1.value.reduce((s, l1) => s + (l1.children ? l1.children.length : 0), 0));

const columns = [
  { title: '分类名称', key: 'name', width: 260 },
  { title: '父分类', key: 'parent', width: 180 },
  { title: '子分类数', key: 'children', width: 110 },
  { title: '排序', key: 'sort', width: 100 },
  { title: '操作', key: 'Action', width: 160 }
];

const getParentName = (parentId: any) => {
  for (const c of categorys.value) {
    if (String(c.id) === String(parentId)) return c.name;
  }
  return '—';
};

const handleQuery = () => {
  loading.value = true;
  axios.get('/category/all').then((resp) => {
    if (resp.data.success) {
      categorys.value = resp.data.content || [];
      level1.value = Tool.array2Tree(categorys.value, 0);
      expandedKeys.value = level1.value.map((n: any) => n.id);
    } else {
      message.error('获取分类失败：' + resp.data.message);
    }
  }).catch((err) => {
    console.error(err);
    message.error('获取分类失败，请检查后端服务');
  }).finally(() => { loading.value = false; });
};

const edit = (record: any) => {
  Object.assign(category, Tool.copy(record));
  category.parent = String(record.parent);
  modalTitle.value = '编辑分类';
  modalOpen.value = true;
};

const add = () => {
  Object.assign(category, { id: undefined, name: '', parent: '0', sort: 0 });
  modalTitle.value = '新增分类';
  modalOpen.value = true;
};

const handleModalOk = () => {
  if (!category.name) {
    message.warning('请填写分类名称');
    return;
  }
  saving.value = true;
  axios.post('/category/save', category).then((resp) => {
    if (resp.data.success) {
      message.success('保存成功');
      modalOpen.value = false;
      handleQuery();
    } else {
      message.error('保存失败：' + resp.data.message);
    }
  }).catch((err) => {
    console.error(err);
    message.error('保存失败');
  }).finally(() => { saving.value = false; });
};

const handleDelete = (id: any) => {
  let hasChildren = false;
  for (const c of level1.value) {
    if (String(c.id) === String(id) && c.children && c.children.length > 0) {
      hasChildren = true;
      break;
    }
  }
  if (hasChildren) {
    message.warning('该节点包含子节点，不能删除');
    return;
  }
  axios.delete('/category/delete/' + id).then((resp) => {
    if (resp.data.success) {
      message.success('删除成功');
      handleQuery();
    } else {
      message.error('删除失败：' + resp.data.message);
    }
  }).catch((err) => {
    console.error(err);
    message.error('删除失败');
  });
};

onMounted(() => handleQuery());
</script>

<style scoped>
.hint-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14px;
  margin-bottom: 16px;
}

.hint-card {
  padding: 15px 16px;
  display: flex;
  align-items: center;
  gap: 14px;
}

.hint-num {
  font-size: 24px;
  font-weight: 800;
  color: var(--ocean-600);
  letter-spacing: -0.5px;
  font-variant-numeric: tabular-nums;
}

.hint-card strong { font-size: 13px; color: var(--ink-800); }

.hint-card p { margin: 2px 0 0; font-size: 11.5px; color: var(--ink-400); }

.table-card { padding: 6px 6px 8px; }

.cat-name { font-weight: 500; color: var(--ink-700); }

.cat-name.root { font-weight: 700; color: var(--ink-900); }

.num { color: var(--ink-500); font-variant-numeric: tabular-nums; }

.row-actions { display: flex; align-items: center; gap: 2px; }

.edit-form { padding-top: 4px; }

.form-hint { font-size: 11.5px; color: var(--ink-400); }

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  border-top: 1px solid var(--line);
  margin-top: 4px;
  padding-top: 16px;
}

@media (max-width: 820px) {
  .hint-row { grid-template-columns: 1fr; }
}
</style>
