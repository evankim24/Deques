import tester.Tester;
import java.util.function.Predicate;

// an abstract class for nodes
abstract class ANode<T> {
  ANode<T> next;
  ANode<T> prev;
  
  // helper for size() to find how many nodes there are not
  // including the sentinel
  abstract int getSize(int total, int acc);
  
  // inserts the given T after this
  void insert(T given) {
    new Node<T>(given, this.next, this);
  }
  
  // inserts the given T before this
  void insertPrev(T given) {
    new Node<T>(given, this, this.prev);
  }
  
  // updates next field to fix order with given node
  void updateNext(ANode<T> given) {
    this.prev = given;
  }
  
  // updates previous field to fix order with given node
  void updatePrev(ANode<T> given) {
    this.next = given;
  }
  
  // helper for removeFrom methods, depending on
  // what given string changes which next/previous is removed
  abstract T remove(String which);
  
  // checks and recurses to see if any node passes the predicate
  // if none do, then returns the header
  abstract ANode<T> passPred(Predicate<T> pred, int acc);
}

// class representing the sentinel node that has no value
class Sentinel<T> extends ANode<T> {
  Sentinel() {
    this.next = this;
    this.prev = this;
  }

  // helper for size() to find how many nodes there are not
  // including the sentinel
  int getSize(int total, int acc) {
    if (acc > 0) {
      return total;
    }
    return this.next.getSize(total, acc + 1);
  }
  
  // checks if the list is empty
  boolean isEmpty(Sentinel<T> header) {
    return header == this.next;
  }
  
  // helper for removeFrom methods, depending on
  // what given string changes which next/previous is removed
  T remove(String which) {
    if (which.equals("Tail")) {
      return this.prev.remove(which);
    }
    else {
      return this.next.remove(which);
    }
  }
  
  // checks and recurses to see if any node passes the predicate
  // if none do, then returns the header
  ANode<T> passPred(Predicate<T> pred, int acc) {
    if (acc > 0) {
      return this;
    }
    else {
      return this.next.passPred(pred, acc + 1);
    }
  }
}

// class representing the node containing data
class Node<T> extends ANode<T> {
  T data;
  
  Node(T data) {
    this.data = data;
    this.next = null;
    this.prev = null;
  }
  
  Node(T data, ANode<T> next, ANode<T> prev) {
    if (next == null || prev == null) {
      throw new IllegalArgumentException(
          "Cannot have null values for next or previous nodes.");
    }
    this.data = data;
    this.next = next;
    this.prev = prev;
    
    this.next.updateNext(this);
    this.prev.updatePrev(this);
  }
  
  // helper for size() to find how many nodes there are not
  // including the sentinel
  int getSize(int total, int acc) {
    return this.next.getSize(total + 1, acc);
  }
  
  // helper for removeFrom[Head/Tail]() methods
  // gets rid of and returns first/last Node's data
  T remove(String which) {
    T returnData = this.data;
    this.prev.updatePrev(this.next);
    this.next.updateNext(this.prev);
    
    return returnData;
  }
  
  // checks and recurses to see if any node passes the predicate
  // if none do, then returns the header
  ANode<T> passPred(Predicate<T> pred, int acc) {
    if (pred.test(this.data)) {
      return this;
    }
    else {
      return this.next.passPred(pred, acc);
    }
  }
}

// class representing a deque with a header
class Deque<T> {
  Sentinel<T> header;
  
  Deque() {
    this.header = new Sentinel<T>();
  }
  
  Deque(Sentinel<T> header) {
    this.header = header;
  }
  
  // counts the number of nodes in a list, without the header node
  int size() {
    return this.header.getSize(0, 0);
  }
  
  // inserts T value at the front of the list
  void addAtHead(T value) {
    this.header.insert(value);
  }
  
  // inserts T value at the tail of the list
  void addAtTail(T value) {
    this.header.insertPrev(value);
  }
  
  // removes the first node from this Deque
  T removeFromHead() {
    if (this.header.isEmpty(this.header)) {
      throw new RuntimeException("Can't remove from empty list");
    }
    
    return this.header.remove("Head");
  }
  
  // removes the last node from this Deque
  T removeFromTail() {
    if (this.header.isEmpty(this.header)) {
      throw new RuntimeException("Can't remove from empty list");
    }
    
    return this.header.remove("Tail");
  }
  
  // produces the first node in this Deque that returns true
  // for the given predicate, unless none pass then return header
  ANode<T> find(Predicate<T> pred) {
    return this.header.passPred(pred, 0);
  }
}

// examples and test class
class ExamplesDeque {
  // example lists
  Deque<String> deque1;
  Deque<String> deque2;
  Deque<Integer> deque3;
  
  Node<String> nodeA;
  Node<String> nodeB;
  Node<String> nodeC;
  Node<String> nodeD;
  
  Node<Integer> node1;
  Node<Integer> node2;
  Node<Integer> node3;
  Node<Integer> node4;
  Node<Integer> node5;
  
  Sentinel<String> sentinel2;
  Sentinel<Integer> sentinel3;
  
  void initData() {
    this.deque1 = new Deque<String>();
    
    this.sentinel2 = new Sentinel<String>();
    this.nodeA = new Node<String>("abc", this.sentinel2, this.sentinel2);
    this.nodeB = new Node<String>("bcd", this.sentinel2, this.nodeA);
    this.nodeC = new Node<String>("cde", this.sentinel2, this.nodeB);
    this.nodeD = new Node<String>("def", this.sentinel2, this.nodeC);
    this.deque2 = new Deque<String>(this.sentinel2);
    
    this.sentinel3 = new Sentinel<Integer>();
    this.node1 = new Node<Integer>(1, this.sentinel3, this.sentinel3);
    this.node2 = new Node<Integer>(4, this.sentinel3, this.node1);
    this.node3 = new Node<Integer>(2, this.sentinel3, this.node2);
    this.node4 = new Node<Integer>(3, this.sentinel3, this.node3);
    this.node5 = new Node<Integer>(5, this.sentinel3, this.node4);
    this.deque3 = new Deque<Integer>(this.sentinel3);
  }
  
  // test link order
  void testOrder(Tester t) {
    initData();
    
    t.checkExpect(this.sentinel2.next, this.nodeA);
    t.checkExpect(this.nodeA.next, this.nodeB);
    t.checkExpect(this.nodeA.prev, this.sentinel2);
    t.checkExpect(this.sentinel2.prev, this.nodeD);
  }
  
  // test updateNext method
  void testUpdateNext(Tester t) {
    initData();
    
    this.sentinel2.updateNext(this.nodeB);
    t.checkExpect(this.sentinel2.prev, this.nodeB);
    this.nodeA.updateNext(this.nodeB);
    t.checkExpect(this.nodeA.prev, this.nodeB);
    this.nodeD.updateNext(this.nodeD);
    t.checkExpect(this.nodeD.prev, this.nodeD);
    
    this.sentinel3.updateNext(this.node2);
    t.checkExpect(this.sentinel3.prev, this.node2);
    this.node1.updateNext(this.node1);
    t.checkExpect(this.node1.prev, this.node1);
    this.node5.updateNext(this.node5);
    t.checkExpect(this.node5.prev, this.node5);
  }
  
  // test updateNext method
  void testUpdatePrev(Tester t) {
    initData();
    
    this.sentinel2.updatePrev(this.nodeB);
    t.checkExpect(this.sentinel2.next, this.nodeB);
    this.nodeA.updatePrev(this.nodeB);
    t.checkExpect(this.nodeA.next, this.nodeB);
    this.nodeD.updatePrev(this.nodeD);
    t.checkExpect(this.nodeD.next, this.nodeD);
    
    this.sentinel3.updatePrev(this.node2);
    t.checkExpect(this.sentinel3.next, this.node2);
    this.node1.updatePrev(this.node1);
    t.checkExpect(this.node1.next, this.node1);
    this.node5.updatePrev(this.node5);
    t.checkExpect(this.node5.next, this.node5);
  }
  
  // test size method
  void testSize(Tester t) {
    initData();
    
    t.checkExpect(this.deque1.size(), 0);
    t.checkExpect(this.deque2.size(), 4);
    t.checkExpect(this.deque3.size(), 5);
  }
  
  // test insert method
  void testInsert(Tester t) {
    initData();
    
    this.deque1.header.insert("test");
    t.checkExpect(this.deque1.header.next, new Node<String>(
        "test", this.deque1.header, this.deque1.header));
    
    this.sentinel2.insert("aaa");
    t.checkExpect(this.sentinel2.next, new Node<String>("aaa", this.nodeA, this.sentinel2));
    
    this.node1.insert(30);
    t.checkExpect(this.node1.next, new Node<Integer>(30, this.node2, this.node1));
  }
  
  // test insertPrev method
  void testInsertPrev(Tester t) {
    initData();
    
    this.deque1.header.insertPrev("test");
    t.checkExpect(this.deque1.header.prev, new Node<String>(
        "test", this.deque1.header, this.deque1.header));
    
    this.sentinel2.insertPrev("aaa");
    t.checkExpect(this.sentinel2.prev, new Node<String>("aaa", this.sentinel2, this.nodeD));
    
    this.node2.insertPrev(30);
    t.checkExpect(this.node2.prev, new Node<Integer>(30, this.node2, this.node1));
  }
  
  // test addAtHead method
  void testAddAtHead(Tester t) {
    initData();
    
    this.deque1.addAtHead("hi");
    t.checkExpect(this.deque1.size(), 1);
    t.checkExpect(this.deque1.header.next, new Node<String>(
        "hi", this.deque1.header, this.deque1.header));
    
    this.deque2.addAtHead("zzz");
    t.checkExpect(this.deque2.size(), 5);
    t.checkExpect(this.sentinel2.next, new Node<String>(
        "zzz", this.nodeA, this.sentinel2));
    
    this.deque3.addAtHead(1);
    t.checkExpect(this.deque3.size(), 6);
    t.checkExpect(this.sentinel3.next, new Node<Integer>(
        1, this.node1, this.sentinel3));
  }
  
  // test addAtTest method
  void testAddAtTail(Tester t) {
    initData();
    
    this.deque1.addAtTail("hi");
    t.checkExpect(this.deque1.size(), 1);
    t.checkExpect(this.deque1.header.prev, new Node<String>(
        "hi", this.deque1.header, this.deque1.header));
    
    this.deque2.addAtTail("zzz");
    t.checkExpect(this.deque2.size(), 5);
    t.checkExpect(this.sentinel2.prev, new Node<String>(
        "zzz", this.sentinel2, this.nodeD));
    
    this.deque3.addAtTail(1);
    t.checkExpect(this.deque3.size(), 6);
    t.checkExpect(this.sentinel3.prev, new Node<Integer>(
        1, this.sentinel3, this.node5));
  }
  
  // test removeFromHead method
  void testRemoveFromHead(Tester t) {
    initData();
    
    t.checkException(new RuntimeException(
        "Can't remove from empty list"), this.deque1, "removeFromHead");
    
    t.checkExpect(this.deque2.removeFromHead(), "abc");
    t.checkExpect(this.deque2.size(), 3);
    t.checkExpect(this.sentinel2.next, this.nodeB);
    
    t.checkExpect(this.deque3.removeFromHead(), 1);
    t.checkExpect(this.deque3.size(), 4);
    t.checkExpect(this.sentinel3.next, this.node2);
  }
  
  // test removeFromTail method
  void testRemoveFromTail(Tester t) {
    initData();
    
    t.checkException(new RuntimeException(
        "Can't remove from empty list"), this.deque1, "removeFromTail");
    
    t.checkExpect(this.deque2.removeFromTail(), "def");
    t.checkExpect(this.deque2.size(), 3);
    t.checkExpect(this.sentinel2.prev, this.nodeC);
    
    t.checkExpect(this.deque3.removeFromTail(), 5);
    t.checkExpect(this.deque3.size(), 4);
    t.checkExpect(this.sentinel3.prev, this.node4);
  }
  
  // test isEmpty method
  void testIsEmpty(Tester t) {
    initData();
    
    t.checkExpect(this.deque1.header.isEmpty(this.deque1.header), true);
    t.checkExpect(this.deque2.header.isEmpty(this.deque2.header), false);
    t.checkExpect(this.deque3.header.isEmpty(this.deque3.header), false);
    t.checkExpect(this.sentinel2.isEmpty(this.sentinel2), false);
    t.checkExpect(this.sentinel3.isEmpty(this.sentinel3), false);
  }
  
  // test remove method
  void testRemove(Tester t) {
    initData();
    
    t.checkExpect(this.sentinel2.remove("Head"), "abc");
    t.checkExpect(this.deque2.size(), 3);
    t.checkExpect(this.sentinel2.next, this.nodeB);
    
    t.checkExpect(this.sentinel3.remove("Head"), 1);
    t.checkExpect(this.deque3.size(), 4);
    t.checkExpect(this.sentinel3.next, this.node2);
    
    initData();
    
    t.checkExpect(this.sentinel2.remove("Tail"), "def");
    t.checkExpect(this.deque2.size(), 3);
    t.checkExpect(this.sentinel2.prev, this.nodeC);
    
    t.checkExpect(this.sentinel3.remove("Tail"), 5);
    t.checkExpect(this.deque3.size(), 4);
    t.checkExpect(this.sentinel3.prev, this.node4);
  }
  
  // test passPred method
  void testPassPred(Tester t) {
    initData();
    
    t.checkExpect(this.sentinel2.passPred(x -> x.startsWith("z"), 0), this.deque2.header);
    t.checkExpect(this.sentinel2.passPred(x -> x.startsWith("abc"), 0), this.nodeA);
    t.checkExpect(this.sentinel2.passPred(x -> x.startsWith("z"), 1), this.deque2.header);
    t.checkExpect(this.sentinel2.passPred(x -> x.startsWith("abc"), 1), this.deque2.header);
  }
  
  // test find method
  void testFind(Tester t) {
    initData();
    
    t.checkExpect(this.deque1.find(x -> x.startsWith("x")), this.deque1.header);
    
    t.checkExpect(this.deque2.find(x -> x.startsWith("z")), this.deque2.header);
    t.checkExpect(this.deque2.find(x -> x.startsWith("cde")), this.nodeC);
    
    t.checkExpect(this.deque3.find(x -> x > 500), this.deque3.header);
    t.checkExpect(this.deque3.find(x -> x > 3), this.node2);
  }
}