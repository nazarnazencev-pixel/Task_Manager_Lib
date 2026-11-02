package ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_lib;

public class TaskManager {
    private int size;
    private int[] elements;

    public class Event {
        private int id;
        private int start_event;
        private int end_event;
        private String description;
    }

    private void resize(int n){
        int[] a = new int[n];
        for (int i = 0; i < Math.min(n, elements.length); i++){
            a[i] = elements[i];
        }
        elements = a;
    }

    public void add(int id){
        if(contains(id)){
            return;
        }
        if(size >= elements.length){
            resize(elements.length + 10);
        }

        elements[size] = id;
        size++;
    }

    public void remove(int id){
        int idx = indexOf(id);

        if(idx < 0){
            return;
        }

        for(int i = idx; i < size-1; i++){
            elements[i] = elements[i+1];
        }
        size--;
    }

    private int indexOf(int id){
        for(int i = 0; i < size; i++){
            if(elements[i] == id){
                return  1;
            }
        }
        return -1;
    }

    public boolean contains(int v) {
        return indexOf(v) >= 0;
    }

    public int size(){
        return size;
    }

    public String reminder(int v){
        String a = "Напоминание";
        return a;
    }


}
