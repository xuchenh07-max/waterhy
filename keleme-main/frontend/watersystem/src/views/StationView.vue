<template>
  <div>
    <div style="margin-bottom: 12px;">
      <el-input style="width: 200px;" placeholder="请输入水站名称" v-model="params.name" clearable></el-input>
      <el-button type="warning" style="margin-left: 10px;" @click="findBySearch()">查询</el-button>
      <el-button type="warning" style="margin-left: 10px;" @click="reset()">清空</el-button>
      <el-button type="primary" style="margin-left: 10px;" @click="add()">新增</el-button>
    </div>
    <div>

      <el-table :data="tableData" style="width: 100%">
        <el-table-column fixed prop="sname" width="150" label="水站名称"></el-table-column>
        <el-table-column width="150" prop="address" label="水站地址"></el-table-column>
        <el-table-column width="150" prop="manager" label="负责人"></el-table-column>
        <el-table-column width="150" prop="telephone" label="负责人电话(账号)"></el-table-column>
        <el-table-column width="150" prop="weidu" label="纬度"></el-table-column>
        <el-table-column width="150" prop="jingdu" label="经度"></el-table-column>
        <el-table-column width="150" fixed="right" label="操作">
          <template slot-scope="scope">
            <el-button type="primary" @click="edit(scope.row)">编辑</el-button>
            <el-popconfirm title="确定删除吗？" @confirm="del(scope.row.sid)">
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

    <el-dialog title="水站信息管理" :visible.sync="dialogFormVisible" width="40%">
      <el-form :model="form" :rules="stationRules" ref="stationForm">
        <el-form-item label="水站名称" prop="sname" label-width="20%">
          <el-input v-model="form.sname" autocomplete="off" style="width: 60%"></el-input>
        </el-form-item>
        
        <el-form-item label="负责人" prop="manager" label-width="20%">
          <el-input v-model="form.manager" autocomplete="off" style="width: 60%"></el-input>
        </el-form-item>

        <el-form-item label="手机号" prop="telephone" label-width="20%">
          <el-input v-model="form.telephone" placeholder="即对外电话且为登录账号" autocomplete="off" style="width: 60%"></el-input>
        </el-form-item>

        <hr style="margin-bottom: 20px; border: 0.5px solid #eee">

        <el-form-item label="登录密码" prop="bossPassword" label-width="20%">
          <el-input v-model="form.bossPassword" placeholder="默认密码 123456" show-password autocomplete="off" style="width: 60%"></el-input>
        </el-form-item>

        <el-form-item label="老板性别" prop="bossGender" label-width="20%">
          <el-radio-group v-model="form.bossGender">
            <el-radio label="男">男</el-radio>
            <el-radio label="女">女</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="水站地址" prop="address" label-width="20%">
          <el-input v-model="form.address" type="textarea" autocomplete="off" style="width: 90%" maxlength="100"
            show-word-limit>
          </el-input>
        </el-form-item>

      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="submit('stationForm')">确 定</el-button>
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
        phone: '',
        pageNum: 1,
        pageSize: 5
      },
      tableData: [],
      total: 0,
      dialogFormVisible: false,
      // 核心修改：在此处预定义所有字段，确保 Vue 的响应式系统能监听到
      form: {
        sname: '',
        manager: '',
        telephone: '',
        bossPassword: '123456',
        bossGender: '男',
        address: '',
        sid: null
      },
      stationRules: {
        sname: [
          { required: true, message: '请输入水站名称', trigger: 'blur' }
        ],
        telephone: [
          { required: true, message: '请输入手机号', trigger: 'blur' },
          { validator: this.validatePhoneNumber, trigger: 'blur' },
        ],
        address: [
          { required: true, message: '请输入详细地址', trigger: 'blur' }
        ],
        manager: [
          { required: true, message: '请输入负责人姓名', trigger: 'blur' }
        ],
        bossPassword: [
          { required: true, message: '请输入登录密码', trigger: 'blur' }
        ],
        bossGender: [
          { required: true, message: '请选择性别', trigger: 'change' }
        ]
      }
    }
  },
  created() {
    this.findBySearch();
  },
  methods: {
    findBySearch() {
      request.get("/station/search", {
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
    add() {
      // 核心修改：使用 Object.assign 或直接赋值重置，确保响应式
      this.form = {
        sname: '',
        manager: '',
        telephone: '',
        bossPassword: '123456',
        bossGender: '男',
        address: '',
        sid: null
      };
      this.dialogFormVisible = true;
      this.$nextTick(() => {
        if(this.$refs.stationForm) {
          this.$refs.stationForm.resetFields();
        }
      });
    },
    validatePhoneNumber(rule, value, callback) {
      const reg = /^1[3456789]\d{9}$/;
      if (!reg.test(value)) {
        callback(new Error('请输入正确的手机号'));
      } else {
        callback();
      }
    },
    edit(obj) {
      // 核心修改：使用 Object.assign 确保旧属性被正确替换并保持响应式
      this.form = Object.assign({}, obj);
      this.dialogFormVisible = true;
      this.$nextTick(() => {
        if(this.$refs.stationForm) {
          this.$refs.stationForm.clearValidate();
        }
      });
    },
    reset() {
      this.params = {
        pageNum: 1,
        pageSize: 5,
        name: '',
      }
      this.findBySearch();
    },
    handleSizeChange(pageSize) {
      this.params.pageSize = pageSize;
      this.findBySearch();
    },
    handleCurrentChange(pageNum) {
      this.params.pageNum = pageNum;
      this.findBySearch();
    },
    submit(stationForm) {
      this.$refs[stationForm].validate((valid) => {
        if (valid) {
          request.post('/station', this.form).then(res => {
            if (res.code === '200') {
              this.$message.success("操作成功");
              this.dialogFormVisible = false;
              this.findBySearch();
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
      request.delete("/station/" + id).then(res => {
        if (res.code === '200') {
          this.$message.success("删除成功");
          this.findBySearch();
        } else {
          this.$message.error(res.msg);
        }
      })
    }
  }
}
</script>