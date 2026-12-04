<template>
  <admin-page
    kicker="ACCOUNTS"
    title="用户管理"
    sub="管理后台登录账号。新增用户需要设置 6-32 位且同时包含数字与字母的密码。"
  >
    <template #actions>
      <a-button type="primary" @click="add">新增用户</a-button>
    </template>

    <div class="toolbar card">
      <div class="toolbar-left">
        <a-input
          v-model:value="param.name"
          placeholder="按昵称搜索"
          allow-clear
          class="search-input"
          @pressEnter="handleQuery({ page: 1, size: pagination.pageSize })"
        />
        <a-button @click="handleQuery({ page: 1, size: pagination.pageSize })">查询</a-button>
      </div>
      <span class="stat-inline">共 <b>{{ pagination.total }}</b> 个账号</span>
    </div>

    <div class="card table-card">
      <a-table
        :dataSource="users"
        :columns="columns"
        :pagination="false"
        :loading="loading"
        row-key="id"
        size="middle"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'loginName'">
            <div class="user-cell">
              <span class="avatar">{{ (record.name || record.loginName || '?').slice(0, 1).toUpperCase() }}</span>
              <div class="user-info">
                <span class="login-name">{{ record.loginName }}</span>
                <span class="uid">#{{ record.id }}</span>
              </div>
            </div>
          </template>

          <template v-else-if="column.key === 'name'">
            <span class="nick">{{ record.name }}</span>
          </template>

          <template v-else-if="column.key === 'role'">
            <span class="tag-soft" :class="{ teal: record.role === 'admin' }">
              {{ record.role === 'admin' ? '管理员' : '普通用户' }}
            </span>
          </template>

          <template v-else-if="column.key === 'Action'">
            <div class="row-actions">
              <a-button type="link" size="small" @click="edit(record)">编辑</a-button>
              <a-button type="link" size="small" @click="reset(record)">重置密码</a-button>
              <a-popconfirm
                title="删除后不可恢复，确认删除？"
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

    <!-- 新增 / 编辑 -->
    <a-modal v-model:open="modalVisible" :title="user.id ? '编辑用户' : '新增用户'" :footer="null" destroy-on-close>
      <a-form layout="vertical" class="edit-form">
        <a-form-item label="登录名" required>
          <a-input v-model:value="user.loginName" :disabled="!!user.id" placeholder="用于登录，创建后不可修改" />
        </a-form-item>
        <a-form-item label="昵称" required>
          <a-input v-model:value="user.name" placeholder="展示在页面右上角" />
        </a-form-item>
        <a-form-item label="角色">
          <a-select v-model:value="user.role" placeholder="选择角色">
            <a-select-option value="user">普通用户（只能浏览、收藏）</a-select-option>
            <a-select-option value="admin">管理员（可以修改电子书、分类、文档）</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item v-if="!user.id" label="密码" required>
          <a-input-password v-model:value="user.password" placeholder="6-32 位，需包含数字和字母" />
        </a-form-item>
        <p v-if="!user.id" class="form-hint">密码会经过前端 md5 加盐后再提交。</p>

        <div class="modal-actions">
          <a-button @click="modalVisible = false">取消</a-button>
          <a-button type="primary" :loading="modalLoading" @click="handleModalOk">保存</a-button>
        </div>
      </a-form>
    </a-modal>

    <!-- 重置密码 -->
    <a-modal v-model:open="resetModalVisible" title="重置密码" :footer="null" destroy-on-close>
      <a-form layout="vertical" class="edit-form">
        <a-form-item label="新密码" required>
          <a-input-password v-model:value="resetPassword.password" placeholder="6-32 位，需包含数字和字母" />
        </a-form-item>
        <div class="modal-actions">
          <a-button @click="resetModalVisible = false">取消</a-button>
          <a-button type="primary" :loading="resetModalLoading" @click="handleResetModalOk">确认重置</a-button>
        </div>
      </a-form>
    </a-modal>
  </admin-page>
</template>

<script lang="ts" setup>
import { onMounted, reactive, ref } from 'vue';
import axios from 'axios';
import { message } from 'ant-design-vue';
import { Tool } from '@/utils/tool';
import AdminPage from '@/components/admin-page.vue';

declare let hexMd5: any;
declare let KEY: any;

const users = ref<any[]>([]);
const loading = ref(false);
const param = reactive<any>({ name: '' });
const pagination = reactive({ current: 1, pageSize: 10, total: 0 });

const user = ref<any>({});
const modalVisible = ref(false);
const modalLoading = ref(false);

const resetPassword = ref<any>({ id: '', password: '' });
const resetModalVisible = ref(false);
const resetModalLoading = ref(false);

const columns = [
  { title: '登录名', key: 'loginName', width: 280 },
  { title: '昵称', key: 'name', width: 200 },
  { title: '角色', key: 'role', width: 140 },
  { title: '操作', key: 'Action', width: 220 }
];

const handleQuery = (params: any) => {
  loading.value = true;
  axios.get('/user/list', {
    params: { page: params.page, size: params.size, name: param.name }
  }).then((response) => {
    const data = response.data;
    if (data.success) {
      users.value = data.content.list || [];
      pagination.current = params.page;
      pagination.total = Number(data.content.total) || 0;
    } else {
      message.error(data.message);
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

const edit = (record: any) => {
  user.value = Tool.copy(record);
  modalVisible.value = true;
};

const add = () => {
  user.value = { role: 'user' };
  modalVisible.value = true;
};

const handleModalOk = () => {
  if (!user.value.loginName) {
    message.warning('请填写登录名');
    return;
  }
  if (!user.value.name) {
    message.warning('请填写昵称');
    return;
  }
  if (!user.value.id) {
    const pwdPattern = /^(?![0-9]+$)(?![a-zA-Z]+$)[0-9A-Za-z]{6,32}$/;
    if (!pwdPattern.test(user.value.password)) {
      message.error('密码至少包含数字和英文，长度 6-32');
      return;
    }
    user.value.password = hexMd5(user.value.password + KEY);
  }
  modalLoading.value = true;
  axios.post('/user/save', user.value).then((resp) => {
    const data = resp.data;
    if (data.success) {
      message.success('保存成功');
      modalVisible.value = false;
      handleQuery({ page: pagination.current, size: pagination.pageSize });
    } else {
      message.error(data.message);
    }
  }).catch((err) => {
    console.error(err);
    message.error('保存失败');
  }).finally(() => { modalLoading.value = false; });
};

const handleDelete = (id: number) => {
  axios.delete('/user/delete/' + id).then((response) => {
    const data = response.data;
    if (data.success) {
      message.success('删除成功');
      handleQuery({ page: pagination.current, size: pagination.pageSize });
    } else {
      message.error(data.message);
    }
  }).catch((err) => {
    console.error(err);
    message.error('删除失败');
  });
};

const reset = (record: any) => {
  resetPassword.value = { id: record.id, password: '' };
  resetModalVisible.value = true;
};

const handleResetModalOk = () => {
  const pwdPattern = /^(?![0-9]+$)(?![a-zA-Z]+$)[0-9A-Za-z]{6,32}$/;
  if (!pwdPattern.test(resetPassword.value.password)) {
    message.error('密码至少包含数字和英文，长度 6-32');
    return;
  }
  resetPassword.value.password = hexMd5(resetPassword.value.password + KEY);
  resetModalLoading.value = true;
  axios.post('/user/resetPassword', resetPassword.value).then((resp) => {
    const data = resp.data;
    if (data.success) {
      resetModalVisible.value = false;
      message.success('重置密码成功！');
    } else {
      message.error(data.message);
    }
  }).catch((err) => {
    console.error(err);
    message.error('重置密码失败');
  }).finally(() => { resetModalLoading.value = false; });
};

onMounted(() => {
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

.search-input { width: 240px; }

.stat-inline { font-size: 12.5px; color: var(--ink-400); }

.stat-inline b { color: var(--ocean-600); font-size: 14px; }

.table-card { padding: 6px 6px 4px; }

.user-cell { display: flex; align-items: center; gap: 10px; }

.avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  font-size: 12.5px;
  font-weight: 700;
  color: #fff;
  background: var(--grad-action);
  flex: none;
}

.user-info { display: flex; flex-direction: column; }

.login-name { font-weight: 600; color: var(--ink-800); font-size: 13px; }

.uid { font-size: 11px; color: #b3c6d4; }

.nick { color: var(--ink-600); }

.row-actions { display: flex; align-items: center; gap: 0; }

.pager { display: flex; justify-content: flex-end; padding: 14px 14px 12px; }

.edit-form { padding-top: 4px; }

.form-hint { margin: -4px 0 12px; font-size: 11.5px; color: var(--ink-400); }

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  border-top: 1px solid var(--line);
  margin-top: 4px;
  padding-top: 16px;
}
</style>
