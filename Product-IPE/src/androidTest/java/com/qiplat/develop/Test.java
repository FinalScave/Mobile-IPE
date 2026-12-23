
package com.qiplat.develop;

import com.rapid.framework.extension.annotation.Import;
import com.rapid.framework.extension.annotation.Qualifier;

public class Test {
    
    @Import
    @Qualifier("stu1")
    private Student student;

    public static class Student {
        public String name;
        public int age;

        public void printName() {
            System.out.println(name);
        }
    }
}
