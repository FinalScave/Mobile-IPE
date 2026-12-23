package com.rapid.android.ui.lifecycle;

import android.annotation.SuppressLint;

import androidx.annotation.IntDef;
import androidx.annotation.MainThread;
import androidx.arch.core.executor.ArchTaskExecutor;
import androidx.core.util.Consumer;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Created by Scave on 2024/9/29
 */
@SuppressWarnings("unchecked")
@SuppressLint("RestrictedApi")
public class LiveList<T> extends LiveData<List<T>> {
    private Queue<ElementMessage> mMessageQueue = new LinkedList<>();

    public LiveList(List<T> value) {
        super(value);
    }

    @MainThread
    @Override
    public void setValue(List<T> value) {
        mMessageQueue.offer(new SetValueMessage<>(value));
        super.setValue(value);
    }

    @MainThread
    public void addElement(T element) {
        assertMainThread("addElement");
        if (mData == null) {
            return;
        }
        List<T> list = (List<T>) mData;
        list.add(element);
        this.mVersion++;
        mMessageQueue.offer(new AddElementMessage<>(list.size() - 1, element));
        dispatchingValue(null);
    }

    @MainThread
    public void insertElement(int index, T element) {
        assertMainThread("insertElement");
        if (mData == null) {
            return;
        }
        List<T> list = (List<T>) mData;
        list.add(index, element);
        this.mVersion++;
        mMessageQueue.offer(new AddElementMessage<>(index, element));
        dispatchingValue(null);
    }

    @MainThread
    public void removeElement(T element) {
        assertMainThread("removeElement");
        if (mData == null) {
            return;
        }
        List<T> list = (List<T>) mData;
        int i = list.indexOf(element);
        if (i < 0) {
            return;
        }
        list.remove(i);
        this.mVersion++;
        mMessageQueue.offer(new RemoveElementMessage<>(i, element));
        dispatchingValue(null);
    }

    @MainThread
    public void removeElementAt(int index) {
        assertMainThread("removeElementAt");
        if (mData == null) {
            return;
        }
        List<T> list = (List<T>) mData;
        T removed = list.remove(index);
        this.mVersion++;
        mMessageQueue.offer(new RemoveElementMessage<>(index, removed));
        dispatchingValue(null);
    }

    @MainThread
    public void updateElement(int index, T element) {
        assertMainThread("updateElement");
        if (mData == null) {
            return;
        }
        List<T> list = ((List<T>) mData);
        list.set(index, element);
        this.mVersion++;
        mMessageQueue.offer(new UpdateElementMessage<>(index, element));
        dispatchingValue(null);
    }

    @MainThread
    public void updateElement(int index, Consumer<T> consumer) {
        assertMainThread("updateElement");
        if (mData == null) {
            return;
        }
        List<T> list = ((List<T>) mData);
        T t = list.get(index);
        consumer.accept(t);
        this.mVersion++;
        mMessageQueue.offer(new UpdateElementMessage<>(index, t));
        dispatchingValue(null);
    }

    public void postAddElement(T element) {
        ArchTaskExecutor.getInstance().postToMainThread(() -> {
            addElement(element);
        });
    }

    public void postInsertElement(int index, T element) {
        ArchTaskExecutor.getInstance().postToMainThread(() -> {
            insertElement(index, element);
        });
    }

    public void postRemoveElement(T element) {
        ArchTaskExecutor.getInstance().postToMainThread(() -> {
            removeElement(element);
        });
    }

    public void postRemoveElementAt(int index) {
        ArchTaskExecutor.getInstance().postToMainThread(() -> {
            removeElementAt(index);
        });
    }

    public void postUpdateElement(int index, T element) {
        ArchTaskExecutor.getInstance().postToMainThread(() -> {
            updateElement(index, element);
        });
    }

    public void postUpdateElement(int index, Consumer<T> consumer) {
        ArchTaskExecutor.getInstance().postToMainThread(() -> {
            updateElement(index, consumer);
        });
    }

    public T getElement(int index) {
        return ((List<T>) mData).get(index);
    }

    public boolean isListEmpty() {
        return mData == null || ((List<T>) mData).isEmpty();
    }

    public int listSize() {
        return mData == null ? 0 : ((List<T>) mData).size();
    }

    /**
     * Traversing all elements of list
     * @param visitor visitor instance
     * @return If stopped during traversal, return false; otherwise, return true
     */
    public boolean visitElement(ElementVisitor<? super T> visitor) {
        List<T> list = (List<T>) mData;
        Iterator<T> iterator = list.iterator();
        int i = 0;
        while (iterator.hasNext()) {
            T next = iterator.next();
            @OperationMask
            int mask = visitor.visitElement(next);
            if ((mask & ElementVisitor.MASK_REMOVE) != 0) {
                iterator.remove();
                this.mVersion++;
                mMessageQueue.offer(new RemoveElementMessage<>(i, next));
                dispatchingValue(null);
            } else if ((mask & ElementVisitor.MASK_MODIFY) != 0) {
                this.mVersion++;
                mMessageQueue.offer(new UpdateElementMessage<>(i, next));
                dispatchingValue(null);
            }
            if ((mask & ElementVisitor.MASK_STOP) != 0) {
                return false;
            }
            i++;
        }
        return true;
    }

    @SuppressWarnings("unchecked")
    @Override
    void considerNotify(ObserverWrapper observer) {
        if (!observer.mActive) {
            return;
        }
        if (!observer.shouldBeActive()) {
            observer.activeStateChanged(false);
            return;
        }
        if (observer.mLastVersion >= mVersion) {
            return;
        }
        observer.mLastVersion = mVersion;

        while (!mMessageQueue.isEmpty()) {
            ElementMessage message = mMessageQueue.poll();
            if (message instanceof SetValueMessage) {
                observer.mObserver.onChanged((List<T>) mData);
            } else if (message instanceof AddElementMessage) {
                if (observer.mObserver instanceof ListObserver) {
                    AddElementMessage<T> msg = (AddElementMessage<T>) message;
                    ((ListObserver) observer.mObserver).onAddElement(msg.index, msg.element);
                } else {
                    observer.mObserver.onChanged((List<T>) mData);
                }
            } else if (message instanceof RemoveElementMessage) {
                if (observer.mObserver instanceof ListObserver) {
                    RemoveElementMessage<T> msg = (RemoveElementMessage<T>) message;
                    ((ListObserver) observer.mObserver).onRemoveElement(msg.index, msg.element);
                } else {
                    observer.mObserver.onChanged((List<T>) mData);
                }
            } else if (message instanceof UpdateElementMessage) {
                if (observer.mObserver instanceof ListObserver) {
                    int index = ((UpdateElementMessage<T>) message).index;
                    T updatedElement = ((UpdateElementMessage<T>) message).element;
                    ((ListObserver) observer.mObserver).onUpdateElement(index, updatedElement);
                } else {
                    observer.mObserver.onChanged((List<T>) mData);
                }
            }
        }
    }

    // =================================== Message definitions ========================================
    interface ElementMessage { }
    static class SetValueMessage<T> implements ElementMessage {
        final List<T> elements;
        public SetValueMessage(List<T> elements) {
            this.elements = elements;
        }
    }
    static class AddElementMessage<T> implements ElementMessage {
        final int index;
        final T element;
        public AddElementMessage(int index, T element) {
            this.index = index;
            this.element = element;
        }
    }
    static class RemoveElementMessage<T> implements ElementMessage {
        final int index;
        final T element;
        public RemoveElementMessage(int index, T element) {
            this.index = index;
            this.element = element;
        }
    }
    static class UpdateElementMessage<T> implements ElementMessage {
        final int index;
        final T element;
        public UpdateElementMessage(int index, T element) {
            this.index = index;
            this.element = element;
        }
    }

    /**
     * Element visitor, used to visit all list elements.
     * During the traversal process, operations can be performed on elements
     */
    public interface ElementVisitor<T> {
        int MASK_CONTINUE = 1;
        int MASK_STOP = 1 << 1;
        int MASK_MODIFY = 1 << 2;
        int MASK_REMOVE = 1 << 3;

        /**
         * Traverse elements
         * @return mask of operation, the masks can be used together
         * <ul>
         *     <li>{@link #MASK_CONTINUE} - Continue to traverse</li>
         *     <li>{@link #MASK_STOP} - Stop traversal</li>
         *     <li>{@link #MASK_MODIFY} - Update current element</li>
         *     <li>{@link #MASK_REMOVE} - Remove current element</li>
         * </ul>
         */
        @OperationMask
        int visitElement(T element);
    }

    @IntDef(value = {
            ElementVisitor.MASK_STOP,
            ElementVisitor.MASK_CONTINUE,
            ElementVisitor.MASK_REMOVE,
            ElementVisitor.MASK_MODIFY
    }, flag = true)
    @Retention(RetentionPolicy.CLASS)
    @Target({ElementType.METHOD, ElementType.FIELD, ElementType.PARAMETER, ElementType.LOCAL_VARIABLE})
    public @interface OperationMask {}
}
