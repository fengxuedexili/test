<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch">
      <el-form-item label="类型" prop="type">
        <el-select v-model="queryParams.type" placeholder="全部" clearable style="width: 150px">
          <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="标题" prop="title">
        <el-input v-model="queryParams.title" placeholder="标题 / 公司名称" clearable style="width: 180px"
                  @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 120px">
          <el-option v-for="d in dict.type.sys_normal_disable" :key="d.value" :label="d.label" :value="d.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd"
                   v-hasPermi="['cms:company:add']">新增</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="companyList" border>
      <el-table-column label="类型" width="110" align="center">
        <template slot-scope="scope">
          <el-tag size="mini" :type="typeTag(scope.row.type)">{{ typeLabel(scope.row.type) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="年份 / 方向" width="110" align="center">
        <template slot-scope="scope">
          <span v-if="scope.row.type === 'partner'">{{ scope.row.partnerType === '1' ? '上游' : '下游' }}</span>
          <span v-else>{{ scope.row.year || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="图片 / Logo" width="100" align="center">
        <template slot-scope="scope">
          <el-image v-if="scope.row.image" :src="scope.row.image" :preview-src-list="[scope.row.image]" fit="cover"
                    style="width: 48px; height: 48px" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="标题 / 公司" prop="title" min-width="180" show-overflow-tooltip />
      <el-table-column label="副标题 / 领域" prop="subtitle" min-width="160" show-overflow-tooltip />
      <el-table-column label="排序" prop="sort" width="70" align="center" />
      <el-table-column label="状态" width="90" align="center">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.sys_normal_disable" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="更新时间" prop="updateTime" width="160" align="center" />
      <el-table-column label="操作" width="150" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)"
                     v-hasPermi="['cms:company:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)"
                     v-hasPermi="['cms:company:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum"
                :limit.sync="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" :visible.sync="open" width="760px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="110px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="展示类型" prop="type">
              <el-select v-model="form.type" placeholder="请选择类型" style="width: 100%" @change="handleTypeChange">
                <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="form.type !== 'partner'">
            <el-form-item label="年份" prop="year">
              <el-input v-model="form.year" maxlength="8" placeholder="如 2025" />
            </el-form-item>
          </el-col>
          <el-col :span="12" v-else>
            <el-form-item label="供应商方向" prop="partnerType">
              <el-radio-group v-model="form.partnerType">
                <el-radio label="1">上游</el-radio>
                <el-radio label="2">下游</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item :label="form.type === 'partner' ? '公司名称' : '标题'" prop="title">
              <el-input v-model="form.title" :placeholder="form.type === 'partner' ? '如 博世传感器' : '如 获红点设计大奖'" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="form.type === 'partner' ? '合作领域' : '副标题'" prop="subtitle">
              <el-input v-model="form.subtitle" :placeholder="form.type === 'partner' ? '如 智能传感与控制' : '一句话说明'" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item :label="form.type === 'partner' ? '公司 Logo' : '配图'" prop="image">
          <image-upload v-model="form.image" :limit="1" />
        </el-form-item>
        <el-form-item v-if="form.type === 'partner'" label="官网链接" prop="linkUrl">
          <el-input v-model="form.linkUrl" maxlength="255" placeholder="https://（可选）" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" maxlength="1000" show-word-limit
                    placeholder="成就说明 / 合作内容 / 创新点" />
        </el-form-item>
        <el-row>
          <el-col :span="8">
            <el-form-item label="排序" prop="sort">
              <el-input-number v-model="form.sort" :min="0" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="16">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio v-for="d in dict.type.sys_normal_disable" :key="d.value" :label="d.value">{{ d.label }}</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" maxlength="500" placeholder="备注（可选）" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="open = false">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>


<script>
import { listCompany, getCompany, addCompany, updateCompany, delCompany } from '@/api/cms/company'

export default {
  name: 'CmsCompany',
  dicts: ['sys_normal_disable'],
  data() {
    return {
      loading: true,
      showSearch: true,
      companyList: [],
      total: 0,
      title: '',
      open: false,
      typeOptions: [
        { value: 'achievement', label: '历年成就' },
        { value: 'partner', label: '供应商' },
        { value: 'innovation', label: '产品创新' }
      ],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        type: undefined,
        title: undefined,
        status: undefined
      },
      form: {},
      rules: {
        type: [{ required: true, message: '展示类型不能为空', trigger: 'change' }],
        title: [{ required: true, message: '标题不能为空', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    typeLabel(type) {
      const hit = this.typeOptions.find(item => item.value === type)
      return hit ? hit.label : type
    },
    typeTag(type) {
      if (type === 'achievement') {
        return 'success'
      }
      if (type === 'partner') {
        return 'warning'
      }
      return 'primary'
    },
    getList() {
      this.loading = true
      listCompany(this.queryParams).then(res => {
        this.companyList = res.rows || []
        this.total = res.total || 0
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    reset() {
      this.form = {
        itemId: undefined,
        type: 'achievement',
        year: undefined,
        title: undefined,
        subtitle: undefined,
        description: undefined,
        image: '',
        linkUrl: undefined,
        partnerType: '1',
        sort: 0,
        status: '0',
        remark: undefined
      }
      if (this.$refs.form) {
        this.resetForm('form')
      }
    },
    handleTypeChange(type) {
      if (type === 'partner' && !this.form.partnerType) {
        this.form.partnerType = '1'
      }
      if (type !== 'partner') {
        this.form.partnerType = undefined
      }
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.queryParams = {
        pageNum: 1,
        pageSize: 10,
        type: undefined,
        title: undefined,
        status: undefined
      }
      this.resetForm('queryForm')
      this.getList()
    },
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '新增公司展示'
    },
    handleUpdate(row) {
      this.reset()
      getCompany(row.itemId).then(res => {
        this.form = res.data
        this.open = true
        this.title = '修改公司展示'
      })
    },
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (!valid) {
          return
        }
        if (this.form.itemId) {
          updateCompany(this.form).then(() => {
            this.$modal.msgSuccess('修改成功')
            this.open = false
            this.getList()
          })
        } else {
          addCompany(this.form).then(() => {
            this.$modal.msgSuccess('新增成功')
            this.open = false
            this.getList()
          })
        }
      })
    },
    handleDelete(row) {
      this.$modal.confirm('确认删除「' + row.title + '」？').then(() => {
        return delCompany(row.itemId)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    }
  }
}
</script>

