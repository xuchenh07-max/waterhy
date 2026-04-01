<template>
  <div>
    <div style="margin-bottom: 12px;">
      <el-input style="width: 200px;" placeholder="请输入学校名称" v-model="params.name" clearable></el-input>
      <el-button type="warning" style="margin-left: 10px;" @click="findBySearch()">查询</el-button>
      <el-button type="primary" style="margin-left: 10px;" @click="add()">新增</el-button>
      <el-button type="success" style="margin-left: 10px;" @click="openImport()">批量导入学生</el-button>
    </div>

    <div>
      <el-table :data="tableData" style="width: 100%">
        <el-table-column fixed prop="id" width="80" label="学校ID"></el-table-column>
        <el-table-column prop="code" width="120" label="学校编码"></el-table-column>
        <el-table-column prop="name" width="180" label="学校名称"></el-table-column>
        
        <el-table-column prop="stationName" width="150" label="所属水站">
          <template slot-scope="scope">
            <span style="color: #606266">{{ scope.row.stationName || '未绑定' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="address" width="200" label="学校地址"></el-table-column>

        <el-table-column label="状态" width="100">
          <template slot-scope="scope">
            <span :style="{ color: scope.row.status === 1 ? '#67C23A' : '#F56C6C' }">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </span>
          </template>
        </el-table-column>

        <el-table-column width="180" fixed="right" label="操作">
          <template slot-scope="scope">
            <el-button type="primary" @click="edit(scope.row)">编辑</el-button>
            <el-popconfirm title="确定删除吗？" @confirm="del(scope.row.id)">
              <el-button slot="reference" type="danger" style="margin-left: 5px;">删除</el-button>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div style="margin-top: 15px;">
      <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange" :current-page="params.pageNum"
        :page-sizes="[5, 10, 15, 20]" :page-size="params.pageSize" layout="total, sizes, prev, pager, next, jumper"
        :total="total">
      </el-pagination>
    </div>

    <el-dialog title="学校信息管理" :visible.sync="dialogFormVisible" width="40%">
      <el-form :model="form" :rules="schoolRules" ref="schoolForm">
        <el-form-item label="学校名称" prop="name" label-width="20%">
          <el-input v-model="form.name" autocomplete="off" style="width: 60%"></el-input>
        </el-form-item>
        
        <el-form-item label="学校编码" prop="code" label-width="20%">
          <el-input v-model="form.code" placeholder="用于识别导入数据" autocomplete="off" style="width: 60%"></el-input>
        </el-form-item>

        <el-form-item label="所属水站" prop="station_id" label-width="20%">
          <el-select v-model="form.station_id" placeholder="请选择负责水站" style="width: 60%">
            <el-option v-for="item in stationList" :key="item.sid" :label="item.sname" :value="item.sid"></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="状态" prop="status" label-width="20%">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="学校地址" prop="address" label-width="20%">
          <el-input v-model="form.address" type="textarea" autocomplete="off" style="width: 90%" maxlength="100"
            show-word-limit>
          </el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="submit('schoolForm')">确 定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="批量导入学生" :visible.sync="importDialogVisible" width="35%">
      <el-form :model="importForm" :rules="importRules" ref="importForm">
        <el-form-item label="所属学校" prop="schoolId" label-width="25%">
          <el-select v-model="importForm.schoolId" placeholder="请选择" style="width: 90%">
            <el-option v-for="item in allSchoolList" :key="item.id" :label="item.name" :value="item.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="学生名单" label-width="25%">
          <el-upload
            class="upload-demo"
            drag
            action="http://localhost:8080/api/user/importStudent"
            :data="{ schoolId: importForm.schoolId }"
            :on-success="successImport"
            :before-upload="beforeImport">
            <i class="el-icon-upload"></i>
            <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
            <div class="el-upload__tip" slot="tip">请上传包含学号、姓名、性别的Excel文件</div>
          </el-upload>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="importDialogVisible = false">关 闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/utils/request';

export default {
  data() {
    return {
      params: {
        name: '',
        pageNum: 1,
        pageSize: 5
      },
      tableData: [],
      stationList: [], 
      allSchoolList: [], // 修改点2：增加专门存放全量学校的数组
      total: 0,
      dialogFormVisible: false,
      importDialogVisible: false,
      form: {
        id: null,
        name: '',
        code: '',
        address: '',
        status: 1,
        station_id: null 
      },
      importForm: {
        schoolId: ''
      },
      schoolRules: {
        name: [{ required: true, message: '请输入学校名称', trigger: 'blur' }],
        code: [{ required: true, message: '请输入学校编码', trigger: 'blur' }],
        station_id: [{ required: true, message: '请选择所属水站', trigger: 'change' }],
        address: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
      },
      importRules: {
        schoolId: [{ required: true, message: '请选择目标学校', trigger: 'change' }]
      }
    }
  },
  created() {
    this.findBySearch();
    this.findAllStations(); 
    this.findAllSchools(); // 修改点3：初始加载所有学校
  },
  methods: {
    // 获取所有水站
    findAllStations() {
      request.get("/station").then(res => {
        if (res.code === '200') {
          this.stationList = res.data;
        }
      })
    },
    // 修改点4：新增获取所有学校的方法（不带分页参数）
    findAllSchools() {
      request.get("/school").then(res => {
        if (res.code === '200') {
          this.allSchoolList = res.data;
        }
      })
    },
    findBySearch() {
      request.get("/school/search", {
        params: this.params
      }).then(res => {
        if (res.code === '200') {
          this.tableData = res.data.list;
          this.total = res.data.total;
        } else {
          this.$message.error(res.msg);
        }
      })
    },
    reset() {
      this.params = { pageNum: 1, pageSize: 5, name: '' };
      this.findBySearch();
    },
    add() {
      this.form = {
        id: null,
        name: '',
        code: '',
        address: '',
        status: 1,
        station_id: null
      };
      this.dialogFormVisible = true;
      this.$nextTick(() => {
        if(this.$refs.schoolForm) {
          this.$refs.schoolForm.resetFields();
        }
      });
    },
    edit(obj) {
      this.form = Object.assign({}, obj);
      this.dialogFormVisible = true;
      this.$nextTick(() => {
        if(this.$refs.schoolForm) {
          this.$refs.schoolForm.clearValidate();
        }
      });
    },
    submit(formName) {
      this.$refs[formName].validate((valid) => {
        if (valid) {
          request.post('/school', this.form).then(res => {
            if (res.code === '200') {
              this.$message.success("操作成功");
              this.dialogFormVisible = false;
              this.findBySearch();
              this.findAllSchools(); // 新增学校后更新全量列表
            } else {
              this.$message.error(res.msg);
            }
          })
        } else {
          this.$message.error('请填写完整信息');
        }
      })
    },
    del(id) {
      request.delete("/school/" + id).then(res => {
        if (res.code === '200') {
          this.$message.success("删除成功");
          this.findBySearch();
          this.findAllSchools(); // 删除后更新全量列表
        } else {
          this.$message.error(res.msg);
        }
      })
    },
    handleSizeChange(pageSize) {
      this.params.pageSize = pageSize;
      this.findBySearch();
    },
    handleCurrentChange(pageNum) {
      this.params.pageNum = pageNum;
      this.findBySearch();
    },
    openImport() {
      this.importForm.schoolId = '';
      this.importDialogVisible = true;
    },
    beforeImport() {
      if (!this.importForm.schoolId) {
        this.$message.warning("请先选择所属学校");
        return false;
      }
      return true;
    },
    successImport(res) {
      if (res.code === '200') {
        this.$message.success("学生信息导入成功！默认密码123456");
        this.importDialogVisible = false;
      } else {
        this.$message.error(res.msg);
      }
    }
  }
}
</script>