package com.qiplat.develop.page.project.create;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.qiplat.develop.R;
import com.qiplat.develop.databinding.ActivityCreateProjectBinding;
import com.rapid.android.ui.lifecycle.ListObserver;
import com.qiplat.develop.viewmodel.project.CreateProjectViewModel;
import com.rapid.android.ui.app.BindingBackActivity;
import com.qiplat.develop.page.project.create.adapter.ProjectTypeAdapter;
import com.rapid.android.ui.widget.input.OptionInputField;
import com.rapid.android.ui.widget.input.TextInputField;
import com.rapid.android.ui.widget.setting.TextSwitchItemView;
import com.rapid.api.framework.common.intent.IntentKeys;
import com.rapid.api.framework.common.intent.RequestCode;
import com.rapid.api.project.TypeDescription;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;
import com.rapid.api.project.Template;
import com.rapid.framework.data.form.Form;
import com.rapid.framework.data.form.FormInput;
import com.rapid.framework.data.form.OptionFormInput;
import com.qiplat.open.ui.util.VibratorUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 创建工程界面
 * @author Scave
 */
public class CreateProject extends BindingBackActivity<ActivityCreateProjectBinding> {

    private CreateProjectViewModel viewModel;
    private ProjectTypeAdapter adapter;
    private Form form;
    private final Set<String> modifiedFormKeys = new HashSet<>();
    private boolean projectNameModified;
    private int currentProjectManagerIndex = -1;
    private String currentTemplateDefaultProjectName;

    @Override
    protected String getPageTitle() {
        return getString(R.string.title_create_project);
    }

    @Override
    public void initViews() {
        this.viewModel = getViewModel(CreateProjectViewModel.class);
        binding.projectTypesSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != currentProjectManagerIndex) {
                    currentProjectManagerIndex = position;
                    clearModifiedFormState();
                }
                viewModel.selectProjectManager(position);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        binding.templateField.setSelectButtonListener(v -> {
            Intent intent = new Intent(CreateProject.this, SelectTemplate.class);
            intent.putExtra(IntentKeys.PROJECT_TYPE_ID, viewModel.currentManager.getValue().getIdentifier());
            mStartActivityForResult(intent, RequestCode.SELECT_PROJECT_TEMPLATE);
        });
        binding.btnCreateProject.setOnClickListener(v -> {
            collectUserInput();
            String projectName = binding.projectNameField.getText();
            FormInput nameFormInput = new FormInput(Project.NAME, "Project Name", "Name of project");
            nameFormInput.setValue(projectName);
            form.addInput(nameFormInput);
            viewModel.createProject(projectName, form);
        });

        withState(viewModel.projectManagers, new ListObserver<>() {
            @Override
            public void onChanged(List<ProjectManager<?>> list) {
                if (!list.isEmpty()) {
                    adapter = new ProjectTypeAdapter(CreateProject.this, getProjectFramework().getManagers());
                    binding.projectTypesSpinner.setAdapter(adapter);
                }
            }
        });
        withState(viewModel.currentManager, projectManager -> {
            if (projectManager == null) {
                return;
            }
            TypeDescription typeDescription = projectManager.getTypeDescription();
            if (projectManager.getTemplateCount() < 1) {
                String tip = getString(R.string.tip_project_template_empty, typeDescription.getName());
                Toast.makeText(this, tip, Toast.LENGTH_SHORT).show();
            }
            Drawable drawable = typeDescription.getIcon();
            if (drawable == null) {
                binding.projectIcon.setImageResource(R.drawable.ic_project_type_default);
            } else {
                binding.projectIcon.setImageDrawable(drawable);
            }
            if (projectManager.getTemplateCount() <= 1) {
                binding.templateFieldRoot.setVisibility(View.GONE);
            } else {
                binding.templateFieldRoot.setVisibility(View.VISIBLE);
            }
        });
        withState(viewModel.currentTemplate, template -> {
            captureModifiedValuesFromViews();
            Form newForm = template.getForm();
            mergeModifiedValues(form, newForm);
            form = newForm;
            buildUiWithForm();
        });
        withState(viewModel.creationState, state -> {
            if (state == CreateProjectViewModel.ProjectCreationState.ERROR_NAME_EMPTY) {
                Toast.makeText(CreateProject.this, R.string.tip_project_name_empty, Toast.LENGTH_SHORT).show();
            } else if (state == CreateProjectViewModel.ProjectCreationState.ERROR_NAME_INVALID) {
                Toast.makeText(CreateProject.this, R.string.tip_project_name_space_invalid, Toast.LENGTH_SHORT).show();
            } else if (state == CreateProjectViewModel.ProjectCreationState.ERROR_NAME_CONFLICT) {
                Toast.makeText(CreateProject.this, R.string.tip_project_name_conflict, Toast.LENGTH_SHORT).show();
            } else if (state == CreateProjectViewModel.ProjectCreationState.ERROR_TEMPLATE_EMPTY) {
                Toast.makeText(this, R.string.tip_project_template_null, Toast.LENGTH_SHORT).show();
            } else if (state == CreateProjectViewModel.ProjectCreationState.FAILED) {
                VibratorUtils.tips(this);
                Toast.makeText(this, viewModel.failedMessage, Toast.LENGTH_SHORT).show();
            } else if (state == CreateProjectViewModel.ProjectCreationState.SUCCEED) {
                VibratorUtils.click(this);
                Intent resIntent = new Intent();
                resIntent.putExtra(
                        IntentKeys.FILE_SELECTION_RESULT,
                        viewModel.project.getProjectDir().getAbsolutePath()
                );
                setResult(RESULT_OK, resIntent);
                mFinish();
            }
        });
        viewModel.scanProjectManagers();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (data != null && resultCode == RESULT_OK) {
            if (requestCode == RequestCode.SELECT_PROJECT_TEMPLATE) {
                int index = data.getIntExtra(IntentKeys.PROJECT_TEMPLATE_INDEX, -1);
                if (index != -1) {
                    viewModel.selectProjectTemplate(index);
                }
            }
        }
    }

    private void buildUiWithForm() {
        Template<?> template = viewModel.currentTemplate.getValue();
        binding.templateField.setText(template.getName());
        currentTemplateDefaultProjectName = template.getDefaultProjectName();
        if (!projectNameModified) {
            binding.projectNameField.setText(currentTemplateDefaultProjectName);
        }
        binding.projectInfoLayout.removeAllViews();
        if (form == null) {
            form = new Form();
            return;
        }
        buildFormInputs();
    }

    private void buildFormInputs() {
        for (FormInput formInput : form.getInputs()) {
            switch (formInput.getKind()) {
                case OPTIONS:
                    addOptionsView(formInput);
                    break;
                case BOOLEAN:
                    addSwitchView(formInput);
                    break;
                default:
                    addInputView(formInput);
                    break;
            }
        }
    }

    private void addOptionsView(FormInput formInput) {
        OptionInputField view = new OptionInputField(this);
        view.setKey(formInput.getKey());
        view.setTitle(formInput.getName());
        OptionFormInput optionMessage = (OptionFormInput) formInput;
        view.addItems(optionMessage.getOptions(), FormInput::getName);
        int selectedIndex = findSelectedOptionIndex(optionMessage);
        FormInput[] options = optionMessage.getOptions();
        if (selectedIndex >= 0 && selectedIndex < options.length) {
            optionMessage.setUserOption(options[selectedIndex]);
            view.setSelection(selectedIndex);
        }
        binding.projectInfoLayout.addView(view);
    }

    private void addSwitchView(FormInput formInput) {
        TextSwitchItemView view = new TextSwitchItemView(this);
        view.setKey(formInput.getKey());
        view.setTitle(formInput.getName());
        view.setDescription(formInput.getDescription());
        Object defaultValue = formInput.getValue();
        if (defaultValue != null) {
            view.setButtonChecked((Boolean) defaultValue);
        }
        binding.projectInfoLayout.addView(view);
    }

    private void addInputView(FormInput formInput) {
        TextInputField view = new TextInputField(this);
        view.setKey(formInput.getKey());
        view.setTitle(formInput.getName());
        view.setHint(formInput.getDescription());
        Object defaultValue = formInput.getValue();
        if (defaultValue != null) {
            view.setText(String.valueOf(defaultValue));
        }
        binding.projectInfoLayout.addView(view);
    }

    private void captureModifiedValuesFromViews() {
        if (currentTemplateDefaultProjectName != null) {
            String projectName = binding.projectNameField.getText();
            if (!Objects.equals(projectName, currentTemplateDefaultProjectName)) {
                projectNameModified = true;
            }
        }
        if (form == null) {
            return;
        }
        for (int i = 0, count = binding.projectInfoLayout.getChildCount(); i < count; i++) {
            View view = binding.projectInfoLayout.getChildAt(i);
            if (view instanceof TextInputField) {
                TextInputField field = (TextInputField) view;
                FormInput input = form.getInput(field.getKey());
                if (input == null) {
                    continue;
                }
                Object value = parseTextInputValue(input, field.getText());
                if (!Objects.equals(input.getValue(), value)) {
                    input.setValue(value);
                    modifiedFormKeys.add(input.getKey());
                }
            } else if (view instanceof TextSwitchItemView) {
                TextSwitchItemView switchItemView = (TextSwitchItemView) view;
                FormInput input = form.getInput(switchItemView.getKey());
                if (input == null) {
                    continue;
                }
                boolean value = switchItemView.isButtonChecked();
                if (!Objects.equals(input.getValue(), value)) {
                    input.setValue(value);
                    modifiedFormKeys.add(input.getKey());
                }
            } else if (view instanceof OptionInputField) {
                OptionInputField itemView = (OptionInputField) view;
                OptionFormInput input = (OptionFormInput) form.getInput(itemView.getKey());
                if (input == null) {
                    continue;
                }
                int index = itemView.getSelection();
                FormInput[] options = input.getOptions();
                if (index < 0 || index >= options.length) {
                    continue;
                }
                FormInput option = options[index];
                if (!Objects.equals(getOptionValue(input), option.getValue())) {
                    input.setUserOption(option);
                    input.setValue(option.getValue());
                    modifiedFormKeys.add(input.getKey());
                }
            }
        }
    }

    private void mergeModifiedValues(Form oldForm, Form newForm) {
        if (oldForm == null || newForm == null) {
            return;
        }
        for (String key : modifiedFormKeys) {
            FormInput oldInput = oldForm.getInput(key);
            FormInput newInput = newForm.getInput(key);
            if (oldInput == null || newInput == null) {
                continue;
            }
            applyInputValue(newInput, oldInput.getValue());
        }
    }

    private void applyInputValue(FormInput input, Object value) {
        if (input instanceof OptionFormInput) {
            applyOptionValue((OptionFormInput) input, value);
        } else if (input.getKind() == FormInput.Kind.BOOLEAN) {
            if (value instanceof Boolean) {
                input.setValue(value);
            }
        } else {
            input.setValue(value);
        }
    }

    private void applyOptionValue(OptionFormInput input, Object value) {
        for (FormInput option : input.getOptions()) {
            if (Objects.equals(option.getValue(), value)) {
                input.setUserOption(option);
                input.setValue(option.getValue());
                return;
            }
        }
    }

    private int findSelectedOptionIndex(OptionFormInput input) {
        FormInput[] options = input.getOptions();
        if (options.length == 0) {
            return -1;
        }
        Object value = getOptionValue(input);
        if (value != null) {
            for (int i = 0; i < options.length; i++) {
                if (Objects.equals(options[i].getValue(), value)) {
                    return i;
                }
            }
        }
        return 0;
    }

    private Object getOptionValue(OptionFormInput input) {
        FormInput option = input.getUserOption();
        return option == null ? input.getValue() : option.getValue();
    }

    private Object parseTextInputValue(FormInput input, String text) {
        if (input.getKind() == FormInput.Kind.INTEGER) {
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException ignored) {
                return text;
            }
        }
        if (input.getKind() == FormInput.Kind.BOOLEAN) {
            return Boolean.parseBoolean(text);
        }
        return text;
    }

    private void clearModifiedFormState() {
        modifiedFormKeys.clear();
        projectNameModified = false;
        currentTemplateDefaultProjectName = null;
    }

    private void collectUserInput() {
        for (int i = 0, count = binding.projectInfoLayout.getChildCount(); i < count; i++) {
            View view = binding.projectInfoLayout.getChildAt(i);
            if (view instanceof TextInputField) {
                TextInputField field = (TextInputField) view;
                FormInput formInput = form.getInput(field.getKey());
                String text = field.getText();
                Object value;
                if (formInput.getKind() == FormInput.Kind.INTEGER) {
                    value = Integer.parseInt(text);
                } else if (formInput.getKind() == FormInput.Kind.BOOLEAN) {
                    value = Boolean.parseBoolean(text);
                } else {
                    value = text;
                }
                formInput.setValue(value);
            } else if (view instanceof TextSwitchItemView) {
                TextSwitchItemView switchItemView = (TextSwitchItemView) view;
                FormInput formInput = form.getInput(switchItemView.getKey());
                formInput.setValue(switchItemView.isButtonChecked());
            } else if (view instanceof OptionInputField) {
                OptionInputField itemView = (OptionInputField) view;
                OptionFormInput message = (OptionFormInput) form.getInput(itemView.getKey());
                int index = itemView.getSelection();
                FormInput option = message.getOptions()[index];
                message.setUserOption(option);
                message.setValue(option.getValue());
            }
        }
    }
}
