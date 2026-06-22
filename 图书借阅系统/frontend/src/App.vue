<script setup>
// 引入 Vue 响应式能力，用于维护页面状态和表单数据。
import { computed, onMounted, reactive, ref } from 'vue'

// 后端接口基础地址，演示时需要先启动 SpringBoot 后端。
const API_BASE = 'http://localhost:8080/api'

// 当前登录用户，未登录时显示登录面板。
const currentUser = ref(null)

// 当前激活菜单，控制主区域展示哪个功能模块。
const activeTab = ref('dashboard')

// 登录表单，默认填入测试账号便于演示。
const loginForm = reactive({
  username: 'admin',
  password: '123456'
})

// 图书、读者、借阅、统计等页面数据。
const books = ref([])
const readers = ref([])
const borrows = ref([])
const categories = ref([])
const dashboard = ref({})
const keyword = ref('')

// 图书表单，用于新增和修改图书。
const bookForm = reactive({
  id: null,
  bookNo: '',
  title: '',
  author: '',
  publisher: '',
  categoryId: 1,
  price: 0,
  totalCount: 1,
  availableCount: 1,
  status: 1
})

// 读者表单，用于新增和修改读者。
const readerForm = reactive({
  id: null,
  readerNo: '',
  name: '',
  phone: '',
  email: '',
  status: 1
})

// 借阅表单，用于选择图书、读者和借阅天数。
const borrowForm = reactive({
  bookId: '',
  readerId: '',
  days: 30
})

// 菜单配置，集中维护功能模块名称。
const menus = [
  { key: 'dashboard', label: '统计首页' },
  { key: 'books', label: '图书管理' },
  { key: 'readers', label: '读者管理' },
  { key: 'borrows', label: '借阅管理' }
]

// 根据是否存在用户信息判断登录状态。
const isLogin = computed(() => Boolean(currentUser.value))

/**
 * 发送后端请求并统一处理响应格式。
 *
 * @param {string} path 接口路径
 * @param {object} options fetch 请求配置
 * @returns {Promise<any>} 接口返回数据
 */
async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: { 'Content-Type': 'application/json' },
    ...options
  })
  const result = await response.json()
  if (!result.success) {
    alert(result.message)
    throw new Error(result.message)
  }
  return result.data
}

/**
 * 完成用户登录并加载首页数据。
 */
async function login() {
  currentUser.value = await request('/auth/login', {
    method: 'POST',
    body: JSON.stringify(loginForm)
  })
  await loadAll()
}

/**
 * 加载全部演示所需数据。
 */
async function loadAll() {
  await Promise.all([loadDashboard(), loadBooks(), loadReaders(), loadBorrows(), loadCategories()])
}

/**
 * 加载统计首页数据。
 */
async function loadDashboard() {
  dashboard.value = await request('/statistics/dashboard')
}

/**
 * 加载图书列表。
 */
async function loadBooks() {
  books.value = await request(`/books?keyword=${encodeURIComponent(keyword.value)}`)
}

/**
 * 加载读者列表。
 */
async function loadReaders() {
  readers.value = await request('/readers')
}

/**
 * 加载借阅记录。
 */
async function loadBorrows() {
  borrows.value = await request('/borrows')
}

/**
 * 加载图书分类。
 */
async function loadCategories() {
  categories.value = await request('/books/categories')
}

/**
 * 提交图书表单，按是否存在 ID 判断新增或修改。
 */
async function saveBook() {
  const method = bookForm.id ? 'PUT' : 'POST'
  const path = bookForm.id ? `/books/${bookForm.id}` : '/books'
  await request(path, { method, body: JSON.stringify(bookForm) })
  resetBookForm()
  await loadBooks()
  await loadDashboard()
}

/**
 * 把选中的图书数据填入表单。
 *
 * @param {object} book 图书行数据
 */
function editBook(book) {
  Object.assign(bookForm, book)
}

/**
 * 清空图书表单。
 */
function resetBookForm() {
  Object.assign(bookForm, {
    id: null,
    bookNo: '',
    title: '',
    author: '',
    publisher: '',
    categoryId: 1,
    price: 0,
    totalCount: 1,
    availableCount: 1,
    status: 1
  })
}

/**
 * 删除图书。
 *
 * @param {number} id 图书 ID
 */
async function deleteBook(id) {
  if (!confirm('确认删除该图书吗？')) return
  await request(`/books/${id}`, { method: 'DELETE' })
  await loadBooks()
  await loadDashboard()
}

/**
 * 提交读者表单，按是否存在 ID 判断新增或修改。
 */
async function saveReader() {
  const method = readerForm.id ? 'PUT' : 'POST'
  const path = readerForm.id ? `/readers/${readerForm.id}` : '/readers'
  await request(path, { method, body: JSON.stringify(readerForm) })
  resetReaderForm()
  await loadReaders()
  await loadDashboard()
}

/**
 * 把选中的读者数据填入表单。
 *
 * @param {object} reader 读者行数据
 */
function editReader(reader) {
  Object.assign(readerForm, reader)
}

/**
 * 清空读者表单。
 */
function resetReaderForm() {
  Object.assign(readerForm, {
    id: null,
    readerNo: '',
    name: '',
    phone: '',
    email: '',
    status: 1
  })
}

/**
 * 删除读者。
 *
 * @param {number} id 读者 ID
 */
async function deleteReader(id) {
  if (!confirm('确认删除该读者吗？')) return
  await request(`/readers/${id}`, { method: 'DELETE' })
  await loadReaders()
  await loadDashboard()
}

/**
 * 提交借阅请求。
 */
async function borrowBook() {
  await request('/borrows', { method: 'POST', body: JSON.stringify(borrowForm) })
  await loadAll()
}

/**
 * 归还指定借阅记录。
 *
 * @param {number} id 借阅记录 ID
 */
async function returnBook(id) {
  await request(`/borrows/${id}/return`, { method: 'PUT' })
  await loadAll()
}

// 登录状态恢复后自动刷新演示数据。
onMounted(() => {
  if (currentUser.value) {
    loadAll()
  }
})
</script>

<template>
  <!-- 登录片段：未登录时只展示系统入口。 -->
  <main v-if="!isLogin" class="login-page">
    <section class="login-panel">
      <h1>图书借阅系统</h1>
      <p>数据库原理课程设计</p>
      <label>
        用户名
        <input v-model="loginForm.username" />
      </label>
      <label>
        密码
        <input v-model="loginForm.password" type="password" />
      </label>
      <button @click="login">登录系统</button>
    </section>
  </main>

  <!-- 主布局片段：登录后显示侧边栏和业务区域。 -->
  <main v-else class="app-shell">
    <aside class="sidebar">
      <h2>图书借阅系统</h2>
      <p>{{ currentUser.realName }} · {{ currentUser.role }}</p>
      <button
        v-for="menu in menus"
        :key="menu.key"
        :class="{ active: activeTab === menu.key }"
        @click="activeTab = menu.key"
      >
        {{ menu.label }}
      </button>
    </aside>

    <section class="content">
      <!-- 统计片段：展示总量、分类统计和借阅排行。 -->
      <section v-if="activeTab === 'dashboard'">
        <h1>统计首页</h1>
        <div class="stats">
          <div><strong>{{ dashboard.bookCount || 0 }}</strong><span>图书数量</span></div>
          <div><strong>{{ dashboard.readerCount || 0 }}</strong><span>读者数量</span></div>
          <div><strong>{{ dashboard.borrowedCount || 0 }}</strong><span>借出数量</span></div>
          <div><strong>{{ dashboard.overdueCount || 0 }}</strong><span>逾期数量</span></div>
        </div>
        <div class="grid">
          <article>
            <h3>分类统计</h3>
            <table>
              <thead><tr><th>分类</th><th>图书种数</th><th>总册数</th></tr></thead>
              <tbody>
                <tr v-for="item in dashboard.categoryStats || []" :key="item.categoryName">
                  <td>{{ item.categoryName }}</td>
                  <td>{{ item.bookCount }}</td>
                  <td>{{ item.totalCopy || 0 }}</td>
                </tr>
              </tbody>
            </table>
          </article>
          <article>
            <h3>借阅排行</h3>
            <table>
              <thead><tr><th>书名</th><th>作者</th><th>次数</th></tr></thead>
              <tbody>
                <tr v-for="item in dashboard.borrowRanking || []" :key="item.title">
                  <td>{{ item.title }}</td>
                  <td>{{ item.author }}</td>
                  <td>{{ item.borrowCount }}</td>
                </tr>
              </tbody>
            </table>
          </article>
        </div>
      </section>

      <!-- 图书管理片段：支持新增、修改、删除、查询。 -->
      <section v-if="activeTab === 'books'">
        <h1>图书管理</h1>
        <div class="toolbar">
          <input v-model="keyword" placeholder="输入书名、作者、分类或编号" />
          <button @click="loadBooks">查询</button>
        </div>
        <form class="form-row" @submit.prevent="saveBook">
          <input v-model="bookForm.bookNo" placeholder="图书编号" required />
          <input v-model="bookForm.title" placeholder="书名" required />
          <input v-model="bookForm.author" placeholder="作者" required />
          <input v-model="bookForm.publisher" placeholder="出版社" />
          <select v-model.number="bookForm.categoryId">
            <option v-for="category in categories" :key="category.id" :value="category.id">{{ category.name }}</option>
          </select>
          <input v-model.number="bookForm.price" type="number" step="0.01" placeholder="价格" />
          <input v-model.number="bookForm.totalCount" type="number" placeholder="总册数" />
          <input v-model.number="bookForm.availableCount" type="number" placeholder="可借册数" />
          <button type="submit">{{ bookForm.id ? '保存修改' : '新增图书' }}</button>
          <button type="button" @click="resetBookForm">清空</button>
        </form>
        <table>
          <thead><tr><th>编号</th><th>书名</th><th>作者</th><th>分类</th><th>库存</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="book in books" :key="book.id">
              <td>{{ book.bookNo }}</td>
              <td>{{ book.title }}</td>
              <td>{{ book.author }}</td>
              <td>{{ book.categoryName }}</td>
              <td>{{ book.availableCount }}/{{ book.totalCount }}</td>
              <td><button @click="editBook(book)">编辑</button><button @click="deleteBook(book.id)">删除</button></td>
            </tr>
          </tbody>
        </table>
      </section>

      <!-- 读者管理片段：维护读者基础信息。 -->
      <section v-if="activeTab === 'readers'">
        <h1>读者管理</h1>
        <form class="form-row" @submit.prevent="saveReader">
          <input v-model="readerForm.readerNo" placeholder="读者编号" required />
          <input v-model="readerForm.name" placeholder="姓名" required />
          <input v-model="readerForm.phone" placeholder="手机号" />
          <input v-model="readerForm.email" placeholder="邮箱" />
          <select v-model.number="readerForm.status">
            <option :value="1">正常</option>
            <option :value="0">停用</option>
          </select>
          <button type="submit">{{ readerForm.id ? '保存修改' : '新增读者' }}</button>
          <button type="button" @click="resetReaderForm">清空</button>
        </form>
        <table>
          <thead><tr><th>编号</th><th>姓名</th><th>手机号</th><th>邮箱</th><th>状态</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="reader in readers" :key="reader.id">
              <td>{{ reader.readerNo }}</td>
              <td>{{ reader.name }}</td>
              <td>{{ reader.phone }}</td>
              <td>{{ reader.email }}</td>
              <td>{{ reader.status === 1 ? '正常' : '停用' }}</td>
              <td><button @click="editReader(reader)">编辑</button><button @click="deleteReader(reader.id)">删除</button></td>
            </tr>
          </tbody>
        </table>
      </section>

      <!-- 借阅管理片段：完成借书、还书和记录查询。 -->
      <section v-if="activeTab === 'borrows'">
        <h1>借阅管理</h1>
        <form class="form-row" @submit.prevent="borrowBook">
          <select v-model.number="borrowForm.bookId" required>
            <option disabled value="">选择图书</option>
            <option v-for="book in books" :key="book.id" :value="book.id">{{ book.title }}</option>
          </select>
          <select v-model.number="borrowForm.readerId" required>
            <option disabled value="">选择读者</option>
            <option v-for="reader in readers" :key="reader.id" :value="reader.id">{{ reader.name }}</option>
          </select>
          <input v-model.number="borrowForm.days" type="number" placeholder="借阅天数" />
          <button type="submit">办理借阅</button>
        </form>
        <table>
          <thead><tr><th>图书</th><th>读者</th><th>借出时间</th><th>应还时间</th><th>状态</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="item in borrows" :key="item.id">
              <td>{{ item.bookTitle }}</td>
              <td>{{ item.readerName }}</td>
              <td>{{ item.borrowTime }}</td>
              <td>{{ item.dueTime }}</td>
              <td>{{ item.status }}</td>
              <td><button v-if="item.status === 'BORROWED'" @click="returnBook(item.id)">归还</button></td>
            </tr>
          </tbody>
        </table>
      </section>
    </section>
  </main>
</template>
