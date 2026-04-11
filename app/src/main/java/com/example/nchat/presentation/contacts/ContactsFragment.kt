package com.example.nchat.presentation.contacts

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.nchat.databinding.FragmentContactsBinding
import com.example.nchat.domain.model.Contact
import com.example.nchat.presentation.chat.ChatActivity
import com.example.nchat.presentation.common.UiState
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ContactsFragment : Fragment() {

    private var _binding: FragmentContactsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ContactsViewModel by viewModels()
    private lateinit var adapter: ContactsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentContactsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSwipeRefresh()
        observeState()
    }

    private fun setupRecyclerView() {
        adapter = ContactsAdapter { contact ->
            openChat(contact)
        }

        binding.rvContacts.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@ContactsFragment.adapter
            setHasFixedSize(false)
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setColorSchemeResources(
            com.example.nchat.R.color.colorPrimary,
            com.example.nchat.R.color.colorAccent
        )
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.syncContacts()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isRefreshing.collect { isRefreshing ->
                binding.swipeRefresh.isRefreshing = isRefreshing
            }
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.contacts.collect { state ->
                    when (state) {
                        is UiState.Loading -> {
                            // Show shimmer or loading
                        }
                        is UiState.Success -> {
                            val contacts = state.data
                            adapter.submitList(contacts)
                            binding.emptyState.isVisible = contacts.isEmpty()
                            binding.rvContacts.isVisible = contacts.isNotEmpty()
                        }
                        is UiState.Error -> {
                            // Show error snackbar
                        }
                    }
                }
            }
        }
    }

    private fun openChat(contact: Contact) {
        val intent = Intent(requireContext(), ChatActivity::class.java).apply {
            putExtra(ChatActivity.EXTRA_CONTACT_ID, contact.contactId)
            putExtra(ChatActivity.EXTRA_CONTACT_NAME, contact.displayName)
            putExtra(ChatActivity.EXTRA_CONTACT_JID, contact.jid)
            putExtra(ChatActivity.EXTRA_CONTACT_AVATAR, contact.avatarUrl)
        }
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
