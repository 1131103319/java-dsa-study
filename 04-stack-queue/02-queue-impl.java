// 队列手写实现(数组/链表/循环队列)
// 预期输出:
// === ArrayQueue 演示 ===
// enqueue: 10 20 30
// front: 10
// dequeue: 10
// dequeue: 20
// size: 1
// isEmpty: false
// dequeue: 30
// isEmpty: true
// === LinkedQueue 演示 ===
// enqueue: 10 20 30
// front: 10
// dequeue: 10
// dequeue: 20
// size: 1
// isEmpty: false
// dequeue: 30
// isEmpty: true
// === CircularQueue 演示 (cap=4) ===
// enqueue(10): front=0, rear=1, size=1
// enqueue(20): front=0, rear=2, size=2
// enqueue(30): front=0, rear=3, size=3
// enqueue(40): front=0, rear=0, size=4 (满)
// dequeue(): 10, front=1, rear=0, size=3
// enqueue(50): front=1, rear=1, size=4 (满, 尾绕回头部)
// dequeue(): 20, front=2, rear=1, size=3
// dequeue(): 30, front=3, rear=1, size=2
// dequeue(): 40, front=0, rear=1, size=1 (头绕回)
// dequeue(): 50, front=1, rear=1, size=0 (空, front==rear)
// === 循环队列判空判满 ===
// 空队列 isEmpty: true
// 入1个 isEmpty: false
// 入到满 isFull: true
// 出1个 isFull: false
// === 浪费一个槽位 vs 计数器法对比 ===
// [浪费槽位法] capacity=4, 实际最多存3个
// 入3个: isFull=true, size=3
// [计数器法] capacity=4, 实际最多存4个
// 入4个: isFull=true, size=4

import java.util.NoSuchElementException;

/** 队列接口 */
interface MyQueue<E> {
    void enqueue(E e);
    E dequeue();
    E front();
    int size();
    boolean isEmpty();
}

/** 数组队列（非循环，演示用——头部出队后搬移，O(n)） */
class ArrayQueue<E> implements MyQueue<E> {
    private Object[] data;
    private int head;  // 队首下标
    private int tail;  // 下一个写入位置
    private static final int DEFAULT_CAP = 8;

    ArrayQueue() { this(DEFAULT_CAP); }
    ArrayQueue(int cap) {
        data = new Object[cap];
        head = 0;
        tail = 0;
    }

    public void enqueue(E e) {
        if (tail == data.length) {
            // 如果 head > 0，先左移搬移；否则扩容
            if (head > 0) {
                compact();
            } else {
                resize(data.length * 2);
            }
        }
        data[tail++] = e;
    }

    @SuppressWarnings("unchecked")
    public E dequeue() {
        if (head == tail) throw new NoSuchElementException("queue is empty");
        E v = (E) data[head];
        data[head] = null;
        head++;
        return v;
    }

    @SuppressWarnings("unchecked")
    public E front() {
        if (head == tail) throw new NoSuchElementException("queue is empty");
        return (E) data[head];
    }

    public int size() { return tail - head; }
    public boolean isEmpty() { return head == tail; }

    private void compact() {
        int sz = tail - head;
        System.arraycopy(data, head, data, 0, sz);
        for (int i = sz; i < tail; i++) data[i] = null;
        head = 0;
        tail = sz;
    }

    private void resize(int newCap) {
        Object[] nd = new Object[newCap];
        int sz = tail - head;
        System.arraycopy(data, head, nd, 0, sz);
        data = nd;
        head = 0;
        tail = sz;
    }
}

/** 链表队列：head 指向队首，tail 指向队尾，入队 O(1) 出队 O(1) */
class LinkedQueue<E> implements MyQueue<E> {
    private static class Node<E> {
        E val;
        Node<E> next;
        Node(E v) { val = v; }
    }
    private Node<E> head;
    private Node<E> tail;
    private int size;

    public void enqueue(E e) {
        Node<E> n = new Node<>(e);
        if (tail == null) {
            head = tail = n;
        } else {
            tail.next = n;
            tail = n;
        }
        size++;
    }

    public E dequeue() {
        if (head == null) throw new NoSuchElementException("queue is empty");
        E v = head.val;
        head = head.next;
        if (head == null) tail = null; // 队空了
        size--;
        return v;
    }

    public E front() {
        if (head == null) throw new NoSuchElementException("queue is empty");
        return head.val;
    }

    public int size() { return size; }
    public boolean isEmpty() { return head == null; }
}

/** 循环队列：用 count 计数器区分空和满 */
class CircularQueue<E> implements MyQueue<E> {
    private Object[] data;
    private int front; // 队首下标
    private int rear;  // 下一个写入位置
    private int count; // 元素个数
    private final int capacity;

    CircularQueue(int cap) {
        if (cap <= 0) throw new IllegalArgumentException("cap must > 0");
        this.capacity = cap;
        data = new Object[cap];
        front = 0;
        rear = 0;
        count = 0;
    }

    public void enqueue(E e) {
        if (count == capacity) throw new IllegalStateException("queue is full");
        data[rear] = e;
        rear = (rear + 1) % capacity;
        count++;
    }

    @SuppressWarnings("unchecked")
    public E dequeue() {
        if (count == 0) throw new NoSuchElementException("queue is empty");
        E v = (E) data[front];
        data[front] = null;
        front = (front + 1) % capacity;
        count--;
        return v;
    }

    @SuppressWarnings("unchecked")
    public E front() {
        if (count == 0) throw new NoSuchElementException("queue is empty");
        return (E) data[front];
    }

    public int size() { return count; }
    public boolean isEmpty() { return count == 0; }
    public boolean isFull() { return count == capacity; }
    public int getFrontIndex() { return front; }
    public int getRearIndex() { return rear; }
}

/** 浪费一个槽位的循环队列：用 (rear+1)%cap == front 判满 */
class CircularQueueSlot<E> implements MyQueue<E> {
    private Object[] data;
    private int front;
    private int rear;
    private final int capacity; // 实际数组大小

    @SuppressWarnings("unchecked")
    CircularQueueSlot(int cap) {
        // 实际分配 cap+1，浪费一个槽位用于区分空和满
        this.capacity = cap + 1;
        data = new Object[this.capacity];
        front = 0;
        rear = 0;
    }

    public void enqueue(E e) {
        if (isFull()) throw new IllegalStateException("queue is full");
        data[rear] = e;
        rear = (rear + 1) % capacity;
    }

    @SuppressWarnings("unchecked")
    public E dequeue() {
        if (isEmpty()) throw new NoSuchElementException("queue is empty");
        E v = (E) data[front];
        data[front] = null;
        front = (front + 1) % capacity;
        return v;
    }

    @SuppressWarnings("unchecked")
    public E front() {
        if (isEmpty()) throw new NoSuchElementException("queue is empty");
        return (E) data[front];
    }

    // 空：front == rear；满：(rear+1)%cap == front
    public boolean isEmpty() { return front == rear; }
    public boolean isFull() { return (rear + 1) % capacity == front; }
    public int size() {
        return (rear - front + capacity) % capacity;
    }
}

/** 演示主类 */
class QueueImpl {
    public static void main(String[] args) {
        System.out.println("=== ArrayQueue 演示 ===");
        demoQueue(new ArrayQueue<>());

        System.out.println("=== LinkedQueue 演示 ===");
        demoQueue(new LinkedQueue<>());

        System.out.println("=== CircularQueue 演示 (cap=4) ===");
        demoCircular();

        System.out.println("=== 循环队列判空判满 ===");
        demoEmptyFull();

        System.out.println("=== 浪费一个槽位 vs 计数器法对比 ===");
        demoSlotVsCount();
    }

    static void demoQueue(MyQueue<Integer> q) {
        q.enqueue(10); q.enqueue(20); q.enqueue(30);
        System.out.println("enqueue: 10 20 30");
        System.out.println("front: " + q.front());
        System.out.println("dequeue: " + q.dequeue());
        System.out.println("dequeue: " + q.dequeue());
        System.out.println("size: " + q.size());
        System.out.println("isEmpty: " + q.isEmpty());
        System.out.println("dequeue: " + q.dequeue());
        System.out.println("isEmpty: " + q.isEmpty());
    }

    static void demoCircular() {
        CircularQueue<Integer> q = new CircularQueue<>(4);
        q.enqueue(10);
        System.out.println("enqueue(10): front=" + q.getFrontIndex()
            + ", rear=" + q.getRearIndex() + ", size=" + q.size());
        q.enqueue(20);
        System.out.println("enqueue(20): front=" + q.getFrontIndex()
            + ", rear=" + q.getRearIndex() + ", size=" + q.size());
        q.enqueue(30);
        System.out.println("enqueue(30): front=" + q.getFrontIndex()
            + ", rear=" + q.getRearIndex() + ", size=" + q.size());
        q.enqueue(40);
        System.out.println("enqueue(40): front=" + q.getFrontIndex()
            + ", rear=" + q.getRearIndex() + ", size=" + q.size() + " (满)");
        int v = q.dequeue();
        System.out.println("dequeue(): " + v + ", front=" + q.getFrontIndex()
            + ", rear=" + q.getRearIndex() + ", size=" + q.size());
        q.enqueue(50);
        System.out.println("enqueue(50): front=" + q.getFrontIndex()
            + ", rear=" + q.getRearIndex() + ", size=" + q.size() + " (满, 尾绕回头部)");
        v = q.dequeue();
        System.out.println("dequeue(): " + v + ", front=" + q.getFrontIndex()
            + ", rear=" + q.getRearIndex() + ", size=" + q.size());
        v = q.dequeue();
        System.out.println("dequeue(): " + v + ", front=" + q.getFrontIndex()
            + ", rear=" + q.getRearIndex() + ", size=" + q.size());
        v = q.dequeue();
        System.out.println("dequeue(): " + v + ", front=" + q.getFrontIndex()
            + ", rear=" + q.getRearIndex() + ", size=" + q.size() + " (头绕回)");
        v = q.dequeue();
        System.out.println("dequeue(): " + v + ", front=" + q.getFrontIndex()
            + ", rear=" + q.getRearIndex() + ", size=" + q.size() + " (空, front==rear)");
    }

    static void demoEmptyFull() {
        CircularQueue<Integer> q = new CircularQueue<>(3);
        System.out.println("空队列 isEmpty: " + q.isEmpty());
        q.enqueue(1);
        System.out.println("入1个 isEmpty: " + q.isEmpty());
        q.enqueue(2);
        q.enqueue(3);
        System.out.println("入到满 isFull: " + q.isFull());
        q.dequeue();
        System.out.println("出1个 isFull: " + q.isFull());
    }

    static void demoSlotVsCount() {
        // 浪费槽位法：声明存3个，实际分配4，最多存3
        CircularQueueSlot<Integer> sq = new CircularQueueSlot<>(3);
        System.out.println("[浪费槽位法] capacity=4, 实际最多存3个");
        sq.enqueue(1); sq.enqueue(2); sq.enqueue(3);
        System.out.println("入3个: isFull=" + sq.isFull() + ", size=" + sq.size());

        // 计数器法：声明存4个，最多存4
        CircularQueue<Integer> cq = new CircularQueue<>(4);
        System.out.println("[计数器法] capacity=4, 实际最多存4个");
        cq.enqueue(1); cq.enqueue(2); cq.enqueue(3); cq.enqueue(4);
        System.out.println("入4个: isFull=" + cq.isFull() + ", size=" + cq.size());
    }
}
